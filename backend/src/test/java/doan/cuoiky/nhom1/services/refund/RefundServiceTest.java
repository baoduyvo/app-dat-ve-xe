package doan.cuoiky.nhom1.services.refund;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static doan.cuoiky.nhom1.support.TestFixtures.refund;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.repositories.RefundRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.payment.RefundErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class RefundServiceTest extends MockitoTestBase {
  @Mock RefundRepository repository;
  @InjectMocks RefundService service;

  private final Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);
  private final Payment payment = payment(booking, PaymentStatus.SUCCESS, PaymentMethod.VN_PAY);

  @ParameterizedTest(name = "con {0} gio -> phi {1}")
  @CsvSource({
    "48,40000",
    "24,40000",
    "23,120000",
    "6,120000",
    "5,200000",
    "2,200000",
    "1,400000",
    "-1,400000"
  })
  void feeDependsOnHoursBeforeDeparture(long hours, String fee) {
    booking.getTrip().setDepartureTime(inHours(hours));
    assertThat(service.calculateCancellationFee(booking, new BigDecimal("400000")))
        .isEqualByComparingTo(fee);
  }

  @Test
  void createRefundRequest() {
    when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
    Refund refund =
        service.createRefundRequest(booking, payment, booking.getUser(), "ban viec", "mo ta");
    assertThat(refund.getStatus()).isEqualTo(RefundStatus.PENDING);
    assertThat(refund.getRequestedAmount()).isEqualByComparingTo("400000");
    assertThat(refund.getCancellationFee()).isEqualByComparingTo("40000");
    assertThat(refund.getApprovedAmount()).isEqualByComparingTo("360000");
    assertThat(refund.getReason()).isEqualTo("ban viec");
  }

  @Test
  void noRefundLessThanTwoHoursBeforeDeparture() {
    booking.getTrip().setDepartureTime(inHours(1));
    assertRejected(RefundErrorCode.NO_REFUND_AVAILABLE);
  }

  @Test
  void refundRequestNeedsConfirmedPaidBooking() {
    booking.setStatus(BookingStatus.CANCELLED);
    assertRejected(RefundErrorCode.BOOKING_ALREADY_CANCELLED);
    booking.setStatus(BookingStatus.PENDING);
    assertRejected(RefundErrorCode.BOOKING_NOT_CONFIRMED);
    booking.setStatus(BookingStatus.CONFIRMED);
    payment.setStatus(PaymentStatus.PENDING);
    assertRejected(RefundErrorCode.PAYMENT_NOT_COMPLETED);
    payment.setStatus(PaymentStatus.SUCCESS);
    payment.setRefundedAt(Instant.now());
    assertRejected(RefundErrorCode.PAYMENT_ALREADY_REFUNDED);
  }

  @Test
  void onlyOnePendingRequestPerBooking() {
    when(repository.findFirstByBookingIdAndStatusOrderByCreatedAtDesc(1L, RefundStatus.PENDING))
        .thenReturn(Optional.of(new Refund()));
    assertRejected(RefundErrorCode.REFUND_ALREADY_PENDING);
  }

  @Test
  void noRefundAfterDeparture() {
    booking.getTrip().setDepartureTime(inHours(-1));
    assertRejected(RefundErrorCode.TRIP_ALREADY_DEPARTED);
  }

  @Test
  void approveThenComplete() {
    User admin = user(9, "admin@test.vn");
    Refund refund = refund(payment, RefundStatus.PENDING);
    service.approveRefund(refund, admin);
    assertThat(refund.getStatus()).isEqualTo(RefundStatus.APPROVED);
    assertThat(refund.getProcessedByUser()).isSameAs(admin);

    service.completeRefund(refund);
    assertThat(refund.getStatus()).isEqualTo(RefundStatus.COMPLETED);
    assertThat(refund.getCompletedAt()).isNotNull();
    assertThat(payment.getRefundedAt()).isNotNull();
  }

  @ParameterizedTest
  @CsvSource(
      value = {"NULL,''", "mo ta,'mo ta\n'"},
      nullValues = "NULL")
  void rejectAndFailAppendReason(String description, String prefix) {
    Refund rejected = refund(payment, RefundStatus.PENDING);
    rejected.setDescription(description);
    service.rejectRefund(rejected, user(9, "admin@test.vn"), "sai thong tin");
    assertThat(rejected.getStatus()).isEqualTo(RefundStatus.REJECTED);
    assertThat(rejected.getDescription()).isEqualTo(prefix + "Rejection reason: sai thong tin");

    Refund failed = refund(payment, RefundStatus.APPROVED);
    failed.setDescription(description);
    service.failRefund(failed, "timeout");
    assertThat(failed.getStatus()).isEqualTo(RefundStatus.FAILED);
    assertThat(failed.getDescription()).isEqualTo(prefix + "Failed: timeout");
  }

  @Test
  void wrongStatusTransitionsAreRejected() {
    Refund done = refund(payment, RefundStatus.COMPLETED);
    User admin = user(9, "admin@test.vn");
    assertBusinessError(
        RefundErrorCode.REFUND_NOT_PENDING.get(), () -> service.approveRefund(done, admin));
    assertBusinessError(
        RefundErrorCode.REFUND_NOT_PENDING.get(), () -> service.rejectRefund(done, admin, "x"));
    assertBusinessError(
        RefundErrorCode.REFUND_NOT_APPROVED.get(), () -> service.completeRefund(done));
    assertBusinessError(
        RefundErrorCode.REFUND_NOT_APPROVED.get(), () -> service.failRefund(done, "x"));
    verify(repository, never()).save(any());
  }

  @Test
  void autoApprovedRefund() {
    when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
    Refund refund =
        service.createAndAutoApproveRefund(
            booking,
            payment,
            booking.getUser(),
            "r",
            "d",
            new BigDecimal("360000"),
            new BigDecimal("40000"));
    assertThat(refund.getStatus()).isEqualTo(RefundStatus.APPROVED);
    assertThat(refund.getProcessedByUser()).isSameAs(booking.getUser());
    assertThat(refund.getApprovedAmount()).isEqualByComparingTo("360000");
  }

  @Test
  void queries() {
    Refund refund = new Refund();
    when(repository.findById(1L)).thenReturn(Optional.of(refund));
    when(repository.findByBookingIdOrderByCreatedAtDesc(2L)).thenReturn(List.of(refund));
    when(repository.findByRequestedByUserIdOrderByCreatedAtDesc(3L)).thenReturn(List.of(refund));
    assertThat(service.getRefundOrThrow(1L)).isSameAs(refund);
    assertThat(service.getRefundsByBookingId(2L)).containsExactly(refund);
    assertThat(service.getRefundsByUserId(3L)).containsExactly(refund);
    assertBusinessError(RefundErrorCode.REFUND_NOT_FOUND.get(), () -> service.getRefundOrThrow(9L));
  }

  private void assertRejected(RefundErrorCode expected) {
    assertBusinessError(
        expected.get(),
        () -> service.createRefundRequest(booking, payment, booking.getUser(), "r", "d"));
    verify(repository, never()).save(any());
  }
}
