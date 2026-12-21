package doan.cuoiky.nhom1.services.system;

import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static doan.cuoiky.nhom1.support.TestFixtures.refund;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.entities.group9.Notification;
import doan.cuoiky.nhom1.dao.repositories.NotificationRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class NotificationServiceTest extends MockitoTestBase {
  @Mock NotificationRepository repository;
  @InjectMocks NotificationService service;

  private final Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);

  @Test
  void savesBookingAndPaymentNotifications() {
    service.sendBookingConfirmed(booking);
    service.sendPaymentFailed(booking);
    ArgumentCaptor<Notification> saved = ArgumentCaptor.forClass(Notification.class);
    verify(repository, times(2)).save(saved.capture());
    assertThat(saved.getAllValues())
        .extracting(Notification::getType)
        .containsExactly("BOOKING_CONFIRMED", "PAYMENT_FAILED");
    assertThat(saved.getAllValues())
        .allMatch(n -> n.getUser() == booking.getUser() && n.getMessage().contains("BKG-1"));
  }

  @Test
  void refundAndCancelEventsOnlyLogForNow() {
    Refund refund =
        refund(payment(booking, PaymentStatus.SUCCESS, PaymentMethod.VN_PAY), RefundStatus.PENDING);
    service.sendRefundRequested(refund);
    service.sendRefundCompleted(refund);
    service.sendRefundRejected(refund);
    service.sendRefundFailed(refund);
    service.sendBookingCancelled(booking);
    verifyNoInteractions(repository);
  }
}
