package doan.cuoiky.nhom1.facade.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.paypal.api.payments.Sale;
import com.paypal.api.payments.Transaction;
import doan.cuoiky.nhom1.configs.integrations.vn_pay.VNPayVerifier;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.payment.PaymentMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentCallbackResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.payment.PaymentUrlResponseDTO;
import doan.cuoiky.nhom1.dtos.request.payment.PaymentRequestDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.services.booking.BookingService;
import doan.cuoiky.nhom1.services.payment.PayPalPaymentService;
import doan.cuoiky.nhom1.services.payment.PaymentService;
import doan.cuoiky.nhom1.services.payment.VNPayPaymentService;
import doan.cuoiky.nhom1.services.promotion.PromotionService;
import doan.cuoiky.nhom1.services.seat.SeatInstanceService;
import doan.cuoiky.nhom1.services.system.NotificationService;
import doan.cuoiky.nhom1.services.ticket.TicketService;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.error.payment.PaymentErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentFacadeImpl extends BaseFacade implements PaymentFacade {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final VNPayPaymentService vnPayPaymentService;
  private final PayPalPaymentService payPalPaymentService;
  private final PaymentService paymentService;
  private final BookingService bookingService;

  private final SeatInstanceService seatInstanceService;
  private final TicketService ticketService;
  private final PromotionService promotionService;
  private final NotificationService notificationService;

  private final VNPayVerifier vnPayVerifier;
  private final PaymentMapper paymentMapper;
  private final ObjectMapper objectMapper;

  @Override
  @Transactional
  public BaseResponse<PaymentUrlResponseDTO> createPaymentUrl(
      PaymentRequestDTO request, String clientIp) {

    Booking booking = bookingService.getBookingOrThrow(request.getBookingId());
    vnPayPaymentService.validateCreatePayment(booking);

    String url;
    PaymentMethod method = request.getPaymentMethod();

    if (method == PaymentMethod.VN_PAY) {
      url = vnPayPaymentService.buildVNPayUrl(booking, request, clientIp);
    } else if (method == PaymentMethod.PAYPAL) {
      url =
          payPalPaymentService.createPayPalPayment(
              booking, BigDecimal.valueOf(request.getAmount()), request.getBookingInfo());
    } else {
      throw new BusinessException(PaymentErrorCode.UNSUPPORTED_PAYMENT_METHOD.get());
    }

    PaymentUrlResponseDTO data = paymentMapper.toPaymentUrlResponse(request, url);

    return BaseResponse.<PaymentUrlResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Payment URL created successfully")
        .data(data)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<PaymentCallbackResponseDTO> handleVNPayCallback(Map<String, String> params) {

    boolean isValidSignature = vnPayVerifier.verify(params);

    if (!isValidSignature) {
      return BaseResponse.<PaymentCallbackResponseDTO>builder()
          .status(HttpStatus.BAD_REQUEST.value())
          .message("Payment failed - Invalid signature")
          .data(PaymentCallbackResponseDTO.invalidSignature())
          .build();
    }

    String responseCode = params.get("vnp_ResponseCode");
    String bookingId = params.get("vnp_TxnRef");

    Booking booking = bookingService.getBookingOrThrow(parseLong(bookingId));
    Payment payment = paymentService.getPaymentByBookingIdOrThrow(booking.getId());

    PaymentCallbackResponseDTO data;
    if ("00".equals(responseCode)) {
      data = handlePaymentSuccess(payment, booking, params);
    } else {
      data = handlePaymentFailure(payment, booking, params);
    }

    return BaseResponse.<PaymentCallbackResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Payment processed successfully")
        .data(data)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<PaymentCallbackResponseDTO> handlePayPalCallback(
      String paymentId, String payerId, Long bookingId) {
    try {
      Booking booking = bookingService.getBookingOrThrow(bookingId);
      Payment payment = paymentService.getPaymentByBookingIdOrThrow(booking.getId());

      com.paypal.api.payments.Payment executedPayment =
          payPalPaymentService.executePayment(paymentId, payerId);

      if ("approved".equals(executedPayment.getState())) {
        Map<String, String> paypalData = extractPayPalData(executedPayment);

        log.info("paypalData: {}", paypalData);

        PaymentCallbackResponseDTO data = handlePaymentSuccess(payment, booking, paypalData);

        return BaseResponse.<PaymentCallbackResponseDTO>builder()
            .status(HttpStatus.OK.value())
            .message("PayPal payment successful")
            .data(data)
            .build();

      } else {
        Map<String, String> paypalData = extractPayPalData(executedPayment);
        PaymentCallbackResponseDTO data = handlePaymentFailure(payment, booking, paypalData);

        return BaseResponse.<PaymentCallbackResponseDTO>builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .message("PayPal payment failed")
            .data(data)
            .build();
      }

    } catch (Exception e) {
      log.error("PayPal callback error: {}", e.getMessage(), e);
      return BaseResponse.<PaymentCallbackResponseDTO>builder()
          .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
          .message("Payment processing failed: " + e.getMessage())
          .build();
    }
  }

  @Override
  @Transactional
  public BaseResponse<PaymentCallbackResponseDTO> handlePayPalCancel(Long bookingId) {
    try {
      Booking booking = bookingService.getBookingOrThrow(bookingId);
      Payment payment = paymentService.getPaymentByBookingIdOrThrow(booking.getId());

      Map<String, String> cancelData = new HashMap<>();
      cancelData.put("status", "cancelled");
      cancelData.put("message", "Payment cancelled by user");

      PaymentCallbackResponseDTO data = handlePaymentFailure(payment, booking, cancelData);

      return BaseResponse.<PaymentCallbackResponseDTO>builder()
          .status(HttpStatus.OK.value())
          .message("Payment cancelled")
          .data(data)
          .build();

    } catch (Exception e) {
      log.error("PayPal cancel error: {}", e.getMessage(), e);
      return BaseResponse.<PaymentCallbackResponseDTO>builder()
          .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
          .message("Payment cancellation failed: " + e.getMessage())
          .build();
    }
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<PaymentDetailResponseDTO> getPaymentDetail(Long paymentId) {
    Payment payment = paymentService.getPaymentOrThrow(paymentId);
    PaymentDetailResponseDTO dto = paymentMapper.toPaymentDetailResponseDTO(payment);

    return BaseResponse.<PaymentDetailResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Payment retrieved successfully")
        .data(dto)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<PaymentDetailResponseDTO> getPaymentDetailByBookingId(Long bookingId) {
    Payment payment = paymentService.getPaymentByBookingIdOrThrow(bookingId);
    PaymentDetailResponseDTO dto = paymentMapper.toPaymentDetailResponseDTO(payment);

    return BaseResponse.<PaymentDetailResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Payment retrieved successfully")
        .data(dto)
        .build();
  }

  /**
   * Unified payment success handler for both VNPay and PayPal Implements idempotency check to
   * prevent duplicate processing
   */
  private PaymentCallbackResponseDTO handlePaymentSuccess(
      Payment payment, Booking booking, Map<String, String> providerData) {

    // Idempotency guard
    if (payment.getStatus() == PaymentStatus.SUCCESS) {
      log.warn("Payment {} already SUCCESS, skipping callback processing", payment.getId());
      return buildSuccessResponse(payment, booking, providerData);
    }

    // Update payment status
    paymentService.markSuccess(payment, providerData);

    // Update booking status
    bookingService.confirm(booking);

    // Update seat instances: HELD -> BOOKED
    seatInstanceService.bookSeats(booking);

    // Generate tickets
    ticketService.generateTickets(booking);

    // Consume promotions
    promotionService.consumePromotions(booking);

    // Send notification
    notificationService.sendBookingConfirmed(booking);

    // Validate amount if available
    validatePaymentAmount(payment, providerData);

    log.info("Payment SUCCESS | paymentId={} | bookingId={}", payment.getId(), booking.getId());

    return buildSuccessResponse(payment, booking, providerData);
  }

  /** Unified payment failure handler for both VNPay and PayPal */
  private PaymentCallbackResponseDTO handlePaymentFailure(
      Payment payment, Booking booking, Map<String, String> providerData) {

    // Update payment status
    paymentService.markFailed(payment, providerData);

    // Cancel booking
    bookingService.cancel(booking);

    // Release seats
    seatInstanceService.releaseSeats(booking);

    // Send notification
    notificationService.sendPaymentFailed(booking);

    log.info("Payment FAILED | paymentId={} | bookingId={}", payment.getId(), booking.getId());

    return buildFailureResponse(payment, booking, providerData);
  }

  private PaymentCallbackResponseDTO buildSuccessResponse(
      Payment payment, Booking booking, Map<String, String> providerData) {

    return PaymentCallbackResponseDTO.builder()
        .status(PaymentStatus.SUCCESS)
        .message("Payment successful")
        .bookingId(booking.getId().toString())
        .transactionNo(
            providerData.getOrDefault("transactionNo", providerData.get("vnp_TransactionNo")))
        .amount(extractAmount(providerData))
        .bankCode(providerData.get("vnp_BankCode"))
        .payDate(providerData.getOrDefault("payDate", providerData.get("vnp_PayDate")))
        .build();
  }

  private PaymentCallbackResponseDTO buildFailureResponse(
      Payment payment, Booking booking, Map<String, String> providerData) {

    String errorMessage =
        providerData.getOrDefault(
            "message", "Payment failed with code: " + providerData.get("vnp_ResponseCode"));

    return PaymentCallbackResponseDTO.builder()
        .status(PaymentStatus.FAILED)
        .message(errorMessage)
        .bookingId(booking.getId().toString())
        .transactionNo(
            providerData.getOrDefault("transactionNo", providerData.get("vnp_TransactionNo")))
        .amount(extractAmount(providerData))
        .bankCode(providerData.get("vnp_BankCode"))
        .payDate(providerData.getOrDefault("payDate", providerData.get("vnp_PayDate")))
        .build();
  }

  private Map<String, String> extractPayPalData(com.paypal.api.payments.Payment payment) {
    Map<String, String> data = new HashMap<>();

    data.put("transactionNo", payment.getId());
    data.put("payDate", payment.getCreateTime());
    data.put("status", payment.getState());

    if (payment.getTransactions() != null && !payment.getTransactions().isEmpty()) {
      Transaction transaction = payment.getTransactions().get(0);

      // GET AMOUNT PAYPAL
      if (transaction.getAmount() != null) {
        data.put("amount", transaction.getAmount().getTotal()); // USD
        data.put("currency", transaction.getAmount().getCurrency()); // USD
      }

      if (transaction.getRelatedResources() != null
          && !transaction.getRelatedResources().isEmpty()) {
        Sale sale = transaction.getRelatedResources().get(0).getSale();
        if (sale != null) {
          data.put("saleId", sale.getId());
          data.put("saleState", sale.getState());
        }
      }
    }

    try {
      data.put("fullResponse", objectMapper.writeValueAsString(payment));
    } catch (Exception e) {
      log.warn("Failed to serialize PayPal response to JSON", e);
      data.put("fullResponse", "{}");
    }

    return data;
  }

  private void validatePaymentAmount(Payment payment, Map<String, String> providerData) {
    String vnpAmountStr = providerData.get("vnp_Amount");
    if (vnpAmountStr != null) {
      long vnpAmount = parseLong(vnpAmountStr) / 100; // VNPay multiplies by 100
      if (payment.getAmount().compareTo(BigDecimal.valueOf(vnpAmount)) != 0) {
        log.error("Payment amount mismatch: DB={}, VNPay={}", payment.getAmount(), vnpAmount);
        throw new BusinessException(PaymentErrorCode.INVALID_PAYMENT_AMOUNT.get());
      }
    }
  }

  private long extractAmount(Map<String, String> providerData) {
    String vnpAmount = providerData.get("vnp_Amount");

    // VNPay
    if (vnpAmount != null) {
      return parseLong(vnpAmount) / 100;
    }

    // PayPal (USD)
    if (providerData.containsKey("amount")) {
      return new BigDecimal(providerData.get("amount"))
          .multiply(BigDecimal.valueOf(25000))
          .longValue();
    }

    return 0L;
  }

  private long parseLong(String value) {
    try {
      return value == null ? 0L : Long.parseLong(value);
    } catch (NumberFormatException e) {
      log.warn("Failed to parse long value: {}", value);
      return 0L;
    }
  }
}
