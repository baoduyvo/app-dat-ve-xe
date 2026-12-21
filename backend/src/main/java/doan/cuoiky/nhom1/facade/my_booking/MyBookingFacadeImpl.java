package doan.cuoiky.nhom1.facade.my_booking;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.repositories.BookingRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.specifications.MyBookingSpecification;
import doan.cuoiky.nhom1.dtos.mapper.booking.BookingMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.CancelMyBookingResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.CancellationFeeResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.MyBookingResponseDTO;
import doan.cuoiky.nhom1.dtos.request.my_booking.MyBookingFilterRequestDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.services.booking.BookingService;
import doan.cuoiky.nhom1.services.payment.PaymentService;
import doan.cuoiky.nhom1.services.refund.PayPalRefundService;
import doan.cuoiky.nhom1.services.refund.RefundService;
import doan.cuoiky.nhom1.services.refund.VNPayRefundService;
import doan.cuoiky.nhom1.services.seat.SeatInstanceService;
import doan.cuoiky.nhom1.services.system.NotificationService;
import doan.cuoiky.nhom1.services.ticket.TicketService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.shared.error.payment.RefundErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.math.BigDecimal;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class MyBookingFacadeImpl extends BaseFacade implements MyBookingFacade {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final BookingRepository bookingRepository;
  private final BookingMapper bookingMapper;

  private final RefundService refundService;
  private final VNPayRefundService vnPayRefundService;
  private final PayPalRefundService payPalRefundService;

  private final PaymentService paymentService;
  private final BookingService bookingService;
  private final SeatInstanceService seatInstanceService;

  private final TicketService ticketService;
  private final NotificationService notificationService;

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<List<MyBookingResponseDTO>> getMyBookings(
      MyBookingFilterRequestDTO requestDTO) {

    User user = getCurrentUser();

    Specification<Booking> spec =
        MyBookingSpecification.builder()
            .withUserId(user.getId())
            .build()
            .and(requestDTO.specification());

    List<Booking> bookings = bookingRepository.findAll(spec, requestDTO.pageable()).getContent();

    List<MyBookingResponseDTO> data = bookings.stream().map(bookingMapper::toMyBookingDto).toList();

    return BaseResponse.<List<MyBookingResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message("Get my bookings successfully")
        .data(data)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<MyBookingResponseDTO> getMyBookingDetail(Long bookingId) {
    User user = getCurrentUser();

    Booking booking =
        bookingRepository
            .findByIdAndUserId(bookingId, user.getId())
            .orElseThrow(() -> new BusinessException(BookingErrorCode.BOOKING_NOT_FOUND.get()));

    return BaseResponse.<MyBookingResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Get booking detail successfully")
        .data(bookingMapper.toMyBookingDto(booking))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<CancelMyBookingResponseDTO> cancelMyBooking(
      Long bookingId, String reason, String description, String clientIp) {

    User user = getCurrentUser();

    Booking booking =
        bookingRepository
            .findByIdAndUserId(bookingId, user.getId())
            .orElseThrow(() -> new BusinessException(BookingErrorCode.BOOKING_NOT_FOUND.get()));

    // Validate booking status
    if (booking.getStatus() == BookingStatus.CANCELLED) {
      throw new BusinessException(BookingErrorCode.BOOKING_ALREADY_CANCELLED.get());
    }

    if (booking.getStatus() != BookingStatus.CONFIRMED) {
      throw new BusinessException(BookingErrorCode.BOOKING_NOT_CANCELLABLE.get());
    }

    // Check if any ticket is already used
    boolean hasUsedTicket =
        booking.getTickets().stream().anyMatch(ticket -> Boolean.TRUE.equals(ticket.getIsUsed()));

    if (hasUsedTicket) {
      throw new BusinessException(BookingErrorCode.BOOKING_HAS_USED_TICKETS.get());
    }

    // If payment was completed, create refund request
    if (booking.getPaymentStatus() == TransactionStatus.PAID) {
      Payment payment = paymentService.getPaymentByBookingIdOrThrow(booking.getId());

      BigDecimal totalAmount = booking.getTotalPrice();
      BigDecimal cancellationFee = refundService.calculateCancellationFee(booking, totalAmount);
      BigDecimal refundAmount = totalAmount.subtract(cancellationFee);

      // Cannot refund if fee is 100%
      if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
        throw new BusinessException(RefundErrorCode.NO_REFUND_AVAILABLE.get());
      }

      // Step 1: Create refund request (APPROVED immediately)
      Refund refund =
          refundService.createAndAutoApproveRefund(
              booking,
              payment,
              user,
              reason != null ? reason : "User cancelled booking",
              description != null ? description : "Instant cancellation",
              refundAmount,
              cancellationFee);

      // Step 2: Process refund through VNPay
      boolean refundSuccess = executeRefund(refund, clientIp);

      if (!refundSuccess) {
        // Mark refund as failed but still cancel booking
        refundService.failRefund(refund, "VNPay refund API failed");

        // Still cancel booking
        bookingService.cancel(booking);
        seatInstanceService.releaseSeats(booking);
        ticketService.invalidateTickets(booking);

        // Notify user about refund failure
        notificationService.sendRefundFailed(refund);

        throw new BusinessException(BookingErrorCode.BOOKING_CANCEL_FAILED.get());
      }

      // Step 3: Complete refund
      refundService.completeRefund(refund);

      // Step 4: Cancel booking & release resources
      bookingService.cancel(booking);
      seatInstanceService.releaseSeats(booking);
      ticketService.invalidateTickets(booking);

      // Step 5: Send notifications
      notificationService.sendRefundCompleted(refund);
      notificationService.sendBookingCancelled(booking);

      String message =
          "Booking cancelled successfully. "
              + "Refund amount: "
              + refundAmount
              + " VND "
              + "(Cancellation fee: "
              + cancellationFee
              + " VND). "
              + "The refund will be processed to your account within 3-5 business days.";

      CancelMyBookingResponseDTO data =
          CancelMyBookingResponseDTO.builder()
              .bookingId(booking.getId())
              .refundAmount(refundAmount)
              .cancellationFee(cancellationFee)
              .status(BookingStatus.CANCELLED)
              .build();

      return BaseResponse.<CancelMyBookingResponseDTO>builder()
          .status(HttpStatus.OK.value())
          .message(message)
          .data(data)
          .build();

    } else {
      // No payment or payment not completed, cancel directly
      bookingService.cancel(booking);
      seatInstanceService.releaseSeats(booking);
      ticketService.invalidateTickets(booking);
      notificationService.sendBookingCancelled(booking);

      CancelMyBookingResponseDTO data =
          CancelMyBookingResponseDTO.builder()
              .bookingId(booking.getId())
              .refundAmount(BigDecimal.ZERO)
              .cancellationFee(BigDecimal.ZERO)
              .status(BookingStatus.CANCELLED)
              .build();

      return BaseResponse.<CancelMyBookingResponseDTO>builder()
          .status(HttpStatus.OK.value())
          .message("Booking cancelled successfully (no payment to refund)")
          .data(data)
          .build();
    }
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<CancellationFeeResponseDTO> calculateCancellationFee(Long bookingId) {

    User user = getCurrentUser();

    Booking booking =
        bookingRepository
            .findByIdAndUserId(bookingId, user.getId())
            .orElseThrow(() -> new BusinessException(BookingErrorCode.BOOKING_NOT_FOUND.get()));

    // Validate
    if (booking.getStatus() != BookingStatus.CONFIRMED) {
      throw new BusinessException(BookingErrorCode.BOOKING_NOT_CANCELLABLE.get());
    }

    // Calculate cancellation fee
    BigDecimal totalAmount = booking.getTotalPrice();
    BigDecimal cancellationFee = refundService.calculateCancellationFee(booking, totalAmount);
    BigDecimal refundAmount = totalAmount.subtract(cancellationFee);

    CancellationFeeResponseDTO data =
        CancellationFeeResponseDTO.builder()
            .totalAmount(totalAmount)
            .cancellationFee(cancellationFee)
            .refundAmount(refundAmount)
            .build();

    return BaseResponse.<CancellationFeeResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Cancellation fee calculated successfully")
        .data(data)
        .build();
  }

  // Execute refund based on payment method
  private boolean executeRefund(Refund refund, String clientIp) {
    Payment payment = refund.getPayment();
    PaymentMethod paymentMethod = payment.getPaymentMethod();

    log.info("Processing refund for payment method: {}", paymentMethod);

    switch (paymentMethod) {
      case VN_PAY:
        return vnPayRefundService.processRefund(refund, clientIp);

      case PAYPAL:
        return payPalRefundService.processRefund(refund);

      default:
        log.error("Unsupported payment method for refund: {}", paymentMethod);
        return false;
    }
  }
}
