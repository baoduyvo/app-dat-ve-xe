package doan.cuoiky.nhom1.services.refund;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.repositories.RefundRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import doan.cuoiky.nhom1.shared.error.payment.RefundErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefundService {

  private final RefundRepository refundRepo;

  // Cancellation fee policy (customize based on business rules)
  private static final BigDecimal FEE_RATE_BEFORE_24H = BigDecimal.valueOf(0.10); // 10%
  private static final BigDecimal FEE_RATE_BEFORE_6H = BigDecimal.valueOf(0.30); // 30%
  private static final BigDecimal FEE_RATE_BEFORE_2H = BigDecimal.valueOf(0.50); // 50%
  private static final BigDecimal NO_REFUND_RATE = BigDecimal.ONE; // 100%

  @Transactional(readOnly = true)
  public Refund getRefundOrThrow(Long id) {
    return refundRepo
        .findById(id)
        .orElseThrow(() -> new BusinessException(RefundErrorCode.REFUND_NOT_FOUND.get()));
  }

  @Transactional(readOnly = true)
  public List<Refund> getRefundsByBookingId(Long bookingId) {
    return refundRepo.findByBookingIdOrderByCreatedAtDesc(bookingId);
  }

  @Transactional(readOnly = true)
  public List<Refund> getRefundsByUserId(Long userId) {
    return refundRepo.findByRequestedByUserIdOrderByCreatedAtDesc(userId);
  }

  private void validateRefundRequest(Booking booking, Payment payment) {
    // Check booking status
    if (booking.getStatus() == BookingStatus.CANCELLED) {
      throw new BusinessException(RefundErrorCode.BOOKING_ALREADY_CANCELLED.get());
    }

    if (booking.getStatus() != BookingStatus.CONFIRMED) {
      throw new BusinessException(RefundErrorCode.BOOKING_NOT_CONFIRMED.get());
    }

    // Check payment status
    if (payment.getStatus() != PaymentStatus.SUCCESS) {
      throw new BusinessException(RefundErrorCode.PAYMENT_NOT_COMPLETED.get());
    }

    // Check if already refunded
    if (payment.getRefundedAt() != null) {
      throw new BusinessException(RefundErrorCode.PAYMENT_ALREADY_REFUNDED.get());
    }

    // Check if there's pending refund
    refundRepo
        .findFirstByBookingIdAndStatusOrderByCreatedAtDesc(booking.getId(), RefundStatus.PENDING)
        .ifPresent(
            refund -> {
              throw new BusinessException(RefundErrorCode.REFUND_ALREADY_PENDING.get());
            });

    // Check if trip has already departed
    Instant tripDepartureTime = booking.getTrip().getDepartureTime();
    if (Instant.now().isAfter(tripDepartureTime)) {
      throw new BusinessException(RefundErrorCode.TRIP_ALREADY_DEPARTED.get());
    }
  }

  public BigDecimal calculateCancellationFee(Booking booking, BigDecimal requestedAmount) {
    Instant now = Instant.now();
    Instant tripDepartureTime = booking.getTrip().getDepartureTime();

    Duration timeUntilDeparture = Duration.between(now, tripDepartureTime);
    long hoursUntilDeparture = timeUntilDeparture.toHours();

    BigDecimal feeRate;
    if (hoursUntilDeparture >= 24) {
      feeRate = FEE_RATE_BEFORE_24H;
    } else if (hoursUntilDeparture >= 6) {
      feeRate = FEE_RATE_BEFORE_6H;
    } else if (hoursUntilDeparture >= 2) {
      feeRate = FEE_RATE_BEFORE_2H;
    } else {
      feeRate = NO_REFUND_RATE;
    }

    return requestedAmount.multiply(feeRate).setScale(2, RoundingMode.HALF_UP);
  }

  @Transactional
  public Refund createRefundRequest(
      Booking booking, Payment payment, User requestedBy, String reason, String description) {

    validateRefundRequest(booking, payment);

    BigDecimal requestedAmount = payment.getAmount();
    BigDecimal cancellationFee = calculateCancellationFee(booking, requestedAmount);
    BigDecimal approvedAmount = requestedAmount.subtract(cancellationFee);

    // Cannot refund if fee is 100%
    if (approvedAmount.compareTo(BigDecimal.ZERO) <= 0) {
      throw new BusinessException(RefundErrorCode.NO_REFUND_AVAILABLE.get());
    }

    Refund refund =
        Refund.builder()
            .booking(booking)
            .payment(payment)
            .requestedByUser(requestedBy)
            .requestedAmount(requestedAmount)
            .approvedAmount(approvedAmount)
            .cancellationFee(cancellationFee)
            .status(RefundStatus.PENDING)
            .reason(reason)
            .description(description)
            .requestedAt(Instant.now())
            .build();

    return refundRepo.save(refund);
  }

  @Transactional
  public void approveRefund(Refund refund, User processedBy) {
    if (refund.getStatus() != RefundStatus.PENDING) {
      throw new BusinessException(RefundErrorCode.REFUND_NOT_PENDING.get());
    }

    refund.setStatus(RefundStatus.APPROVED);
    refund.setProcessedByUser(processedBy);
    refund.setProcessedAt(Instant.now());

    refundRepo.save(refund);
  }

  @Transactional
  public void rejectRefund(Refund refund, User processedBy, String reason) {
    if (refund.getStatus() != RefundStatus.PENDING) {
      throw new BusinessException(RefundErrorCode.REFUND_NOT_PENDING.get());
    }

    refund.setStatus(RefundStatus.REJECTED);
    refund.setProcessedByUser(processedBy);
    refund.setProcessedAt(Instant.now());
    refund.setDescription(
        (refund.getDescription() != null ? refund.getDescription() + "\n" : "")
            + "Rejection reason: "
            + reason);

    refundRepo.save(refund);
  }

  @Transactional
  public void completeRefund(Refund refund) {
    if (refund.getStatus() != RefundStatus.APPROVED) {
      throw new BusinessException(RefundErrorCode.REFUND_NOT_APPROVED.get());
    }

    refund.setStatus(RefundStatus.COMPLETED);
    refund.setCompletedAt(Instant.now());

    // Mark payment as refunded
    Payment payment = refund.getPayment();
    payment.setRefundedAt(Instant.now());

    refundRepo.save(refund);
  }

  @Transactional
  public void failRefund(Refund refund, String errorMessage) {
    if (refund.getStatus() != RefundStatus.APPROVED) {
      throw new BusinessException(RefundErrorCode.REFUND_NOT_APPROVED.get());
    }

    refund.setStatus(RefundStatus.FAILED);
    refund.setDescription(
        (refund.getDescription() != null ? refund.getDescription() + "\n" : "")
            + "Failed: "
            + errorMessage);

    refundRepo.save(refund);
  }

  @Transactional
  public Refund createAndAutoApproveRefund(
      Booking booking,
      Payment payment,
      User requestedBy,
      String reason,
      String description,
      BigDecimal refundAmount,
      BigDecimal cancellationFee) {

    // Validate basic requirements
    validateRefundRequest(booking, payment);

    Refund refund =
        Refund.builder()
            .booking(booking)
            .payment(payment)
            .requestedByUser(requestedBy)
            .processedByUser(requestedBy)
            .requestedAmount(payment.getAmount())
            .approvedAmount(refundAmount)
            .cancellationFee(cancellationFee)
            .status(RefundStatus.APPROVED)
            .reason(reason)
            .description(description)
            .requestedAt(Instant.now())
            .processedAt(Instant.now())
            .build();

    return refundRepo.save(refund);
  }
}
