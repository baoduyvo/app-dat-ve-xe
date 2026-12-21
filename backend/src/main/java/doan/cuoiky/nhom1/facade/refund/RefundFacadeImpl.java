package doan.cuoiky.nhom1.facade.refund;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.refund.RefundMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.refund.RefundDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.request.refund.RefundProcessDTO;
import doan.cuoiky.nhom1.dtos.request.refund.RefundRequestDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.services.booking.BookingService;
import doan.cuoiky.nhom1.services.payment.PaymentService;
import doan.cuoiky.nhom1.services.refund.PayPalRefundService;
import doan.cuoiky.nhom1.services.refund.RefundService;
import doan.cuoiky.nhom1.services.refund.VNPayRefundService;
import doan.cuoiky.nhom1.services.seat.SeatInstanceService;
import doan.cuoiky.nhom1.services.system.NotificationService;
import doan.cuoiky.nhom1.services.ticket.TicketService;
import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefundFacadeImpl extends BaseFacade implements RefundFacade {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final RefundService refundService;
  private final PaymentService paymentService;
  private final BookingService bookingService;

  private final SeatInstanceService seatInstanceService;
  private final TicketService ticketService;

  private final VNPayRefundService vnPayRefundService;
  private final PayPalRefundService payPalRefundService;

  private final NotificationService notificationService;
  private final RefundMapper refundMapper;

  @Override
  @Transactional
  public BaseResponse<RefundDetailResponseDTO> requestRefund(
      Long bookingId, RefundRequestDTO requestDTO) {

    // Validate entities
    Booking booking = bookingService.getBookingOrThrow(bookingId);
    Payment payment = paymentService.getPaymentByBookingIdOrThrow(bookingId);
    User requestedBy = getCurrentUser();

    // Verify ownership
    if (!booking.getUser().getId().equals(requestedBy.getId())) {
      return BaseResponse.<RefundDetailResponseDTO>builder()
          .status(HttpStatus.FORBIDDEN.value())
          .message("You don't have permission to refund this booking")
          .build();
    }

    // Create refund request
    Refund refund =
        refundService.createRefundRequest(
            booking, payment, requestedBy, requestDTO.getReason(), requestDTO.getDescription());

    // Send notification to admin
    notificationService.sendRefundRequested(refund);

    RefundDetailResponseDTO data = refundMapper.toRefundDetailResponseDTO(refund);

    return BaseResponse.<RefundDetailResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Refund request submitted successfully")
        .data(data)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<RefundDetailResponseDTO> processRefund(
      Long refundId, RefundProcessDTO processDTO, String clientIp) {

    Refund refund = refundService.getRefundOrThrow(refundId);
    User processedBy = getCurrentUser();

    if (processDTO.isApproved()) {
      // Approve refund
      refundService.approveRefund(refund, processedBy);

      // Process refund with VNPay or PAYPAL
      boolean success = executeRefund(refund, clientIp);

      if (success) {
        // Complete refund && Cancel booking
        refundService.completeRefund(refund);
        bookingService.cancel(refund.getBooking());

        // Release seats && Invalidate tickets
        seatInstanceService.releaseSeats(refund.getBooking());
        ticketService.invalidateTickets(refund.getBooking());

        // Send notification
        notificationService.sendRefundCompleted(refund);

        return BaseResponse.<RefundDetailResponseDTO>builder()
            .status(HttpStatus.OK.value())
            .message("Refund processed and completed successfully")
            .data(refundMapper.toRefundDetailResponseDTO(refund))
            .build();
      } else {
        // Fail refund
        refundService.failRefund(refund, "VNPay refund failed");
        notificationService.sendRefundFailed(refund);

        return BaseResponse.<RefundDetailResponseDTO>builder()
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .message("Refund processing failed")
            .data(refundMapper.toRefundDetailResponseDTO(refund))
            .build();
      }
    } else {
      // Reject refund
      refundService.rejectRefund(refund, processedBy, processDTO.getReason());
      notificationService.sendRefundRejected(refund);

      return BaseResponse.<RefundDetailResponseDTO>builder()
          .status(HttpStatus.OK.value())
          .message("Refund request rejected")
          .data(refundMapper.toRefundDetailResponseDTO(refund))
          .build();
    }
  }

  /// Execute refund based on payment method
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

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<RefundDetailResponseDTO> getRefundDetail(Long refundId) {

    Refund refund = refundService.getRefundOrThrow(refundId);
    User user = getCurrentUser();

    // Verify ownership or admin access
    if (!user.hasRole(DefaultRoleName.ADMIN)
        && !refund.getRequestedByUser().getId().equals(user.getId())) {
      return BaseResponse.<RefundDetailResponseDTO>builder()
          .status(HttpStatus.FORBIDDEN.value())
          .message("Access denied")
          .build();
    }

    RefundDetailResponseDTO data = refundMapper.toRefundDetailResponseDTO(refund);

    return BaseResponse.<RefundDetailResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Refund retrieved successfully")
        .data(data)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<List<RefundDetailResponseDTO>> getRefundsByBooking(Long bookingId) {

    Booking booking = bookingService.getBookingOrThrow(bookingId);
    User user = getCurrentUser();

    // Verify ownership
    if (!booking.getUser().getId().equals(user.getId())) {
      return BaseResponse.<List<RefundDetailResponseDTO>>builder()
          .status(HttpStatus.FORBIDDEN.value())
          .message("Access denied")
          .build();
    }

    List<Refund> refunds = refundService.getRefundsByBookingId(bookingId);

    List<RefundDetailResponseDTO> data =
        refunds.stream().map(refundMapper::toRefundDetailResponseDTO).toList();

    return BaseResponse.<List<RefundDetailResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message("Refunds retrieved successfully")
        .data(data)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<List<RefundDetailResponseDTO>> getUserRefunds() {

    User user = getCurrentUser();
    List<Refund> refunds = refundService.getRefundsByUserId(user.getId());

    List<RefundDetailResponseDTO> data =
        refunds.stream().map(refundMapper::toRefundDetailResponseDTO).toList();

    return BaseResponse.<List<RefundDetailResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message("User refunds retrieved successfully")
        .data(data)
        .build();
  }
}
