package doan.cuoiky.nhom1.services.payment;

import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.configs.integrations.vn_pay.VNPayVerifier;
import doan.cuoiky.nhom1.configs.properties.VNPayProperties;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.repositories.PaymentRepository;
import doan.cuoiky.nhom1.dtos.request.payment.PaymentRequestDTO;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.shared.error.booking.SeatErrorCode;
import doan.cuoiky.nhom1.shared.error.payment.PaymentErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class VNPayPaymentService {

  private final PaymentRepository paymentRepo;
  private final VNPayProperties vnPayProperties;
  private final VNPayVerifier vnPayVerifier;

  private final ObjectMapper objectMapper;

  public void validateCreatePayment(Booking booking) {

    if (booking.getStatus() != BookingStatus.PENDING) {
      throw new BusinessException(BookingErrorCode.BOOKING_NOT_PAYABLE.get());
    }

    if (booking.getPaymentStatus() == TransactionStatus.PAID) {
      throw new BusinessException(BookingErrorCode.BOOKING_ALREADY_PAID.get());
    }

    paymentRepo
        .findFirstByBookingIdOrderByCreatedAtDesc(booking.getId())
        .ifPresent(
            payment -> {
              if (payment.getStatus() == PaymentStatus.SUCCESS) {
                throw new BusinessException(PaymentErrorCode.PAYMENT_ALREADY_COMPLETED.get());
              }
              if (payment.getStatus() == PaymentStatus.PENDING) {
                throw new BusinessException(PaymentErrorCode.PAYMENT_IN_PROGRESS.get());
              }
            });

    Instant now = Instant.now();

    booking
        .getSeatInstances()
        .forEach(
            seat -> {
              if (seat.getStatus() != SeatInstancesStatus.HELD) {
                throw new BusinessException(SeatErrorCode.SEAT_NOT_HELD.get());
              }

              if (seat.getHeldUntil() == null || seat.getHeldUntil().isBefore(now)) {
                throw new BusinessException(SeatErrorCode.SEAT_HOLD_EXPIRED.get());
              }
            });
  }

  public String buildVNPayUrl(Booking booking, PaymentRequestDTO requestDTO, String clientIp) {

    validateCreatePayment(booking);

    paymentRepo
        .findFirstByBookingIdOrderByCreatedAtDesc(booking.getId())
        .filter(p -> p.getStatus() == PaymentStatus.PENDING)
        .ifPresent(
            p -> {
              throw new BusinessException(PaymentErrorCode.PAYMENT_IN_PROGRESS.get());
            });

    Payment payment =
        Payment.builder()
            .booking(booking)
            .amount(BigDecimal.valueOf(requestDTO.getAmount()))
            .status(PaymentStatus.PENDING)
            .paymentMethod(PaymentMethod.VN_PAY)
            .transactionId(UUID.randomUUID().toString())
            .build();

    paymentRepo.save(payment);

    Map<String, String> vnpParams = new HashMap<>();
    vnpParams.put("vnp_Version", "2.1.0");
    vnpParams.put("vnp_Command", "pay");
    vnpParams.put("vnp_TmnCode", vnPayProperties.getTmnCode());
    vnpParams.put("vnp_Amount", String.valueOf(requestDTO.getAmount() * 100)); // VND
    vnpParams.put("vnp_CurrCode", "VND");
    vnpParams.put("vnp_TxnRef", requestDTO.getBookingId().toString());
    vnpParams.put("vnp_OrderInfo", requestDTO.getBookingInfo());
    vnpParams.put("vnp_OrderType", "other");
    vnpParams.put("vnp_Locale", "vn");
    vnpParams.put("vnp_ReturnUrl", vnPayProperties.getReturnUrl());
    vnpParams.put("vnp_IpAddr", clientIp);

    Calendar cld = Calendar.getInstance(TimeZone.getTimeZone("Etc/GMT+7"));
    SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMddHHmmss");
    String vnpCreateDate = formatter.format(cld.getTime());
    vnpParams.put("vnp_CreateDate", vnpCreateDate);

    cld.add(Calendar.MINUTE, 15);
    String vnpExpireDate = formatter.format(cld.getTime());
    vnpParams.put("vnp_ExpireDate", vnpExpireDate);

    List<String> fieldNames = new ArrayList<>(vnpParams.keySet());
    Collections.sort(fieldNames);

    StringBuilder hashData = new StringBuilder();
    StringBuilder query = new StringBuilder();

    for (String fieldName : fieldNames) {
      String fieldValue = vnpParams.get(fieldName);
      if (fieldValue != null && !fieldValue.isEmpty()) {
        hashData
            .append(fieldName)
            .append('=')
            .append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII));
        query
            .append(URLEncoder.encode(fieldName, StandardCharsets.US_ASCII))
            .append('=')
            .append(URLEncoder.encode(fieldValue, StandardCharsets.US_ASCII));

        if (!fieldName.equals(fieldNames.get(fieldNames.size() - 1))) {
          query.append('&');
          hashData.append('&');
        }
      }
    }

    String vnpSecureHash =
        vnPayVerifier.hmacSHA512(vnPayProperties.getHashSecret(), hashData.toString());
    query.append("&vnp_SecureHash=").append(vnpSecureHash);

    return vnPayProperties.getPaymentUrl() + "?" + query;
  }

  private String toJson(Object obj) {
    try {
      return objectMapper.writeValueAsString(obj);
    } catch (Exception e) {
      return "{}";
    }
  }
}
