package doan.cuoiky.nhom1.services.booking;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.BookingRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class BookingServiceTest extends MockitoTestBase {
  @Mock BookingRepository repository;
  @InjectMocks BookingService service;

  private final Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);

  @Test
  void findsBookingOrFails() {
    when(repository.findById(1L)).thenReturn(Optional.of(booking));
    assertThat(service.getBookingOrThrow(1L)).isSameAs(booking);
    assertBusinessError(
        BookingErrorCode.BOOKING_NOT_FOUND.get(), () -> service.getBookingOrThrow(2L));
  }

  @Test
  void saveConfirmCancel() {
    service.saveBooking(booking);
    service.confirm(booking);
    assertThat(booking.getStatus()).isEqualTo(BookingStatus.CONFIRMED);
    assertThat(booking.getPaymentStatus()).isEqualTo(TransactionStatus.PAID);
    assertThat(booking.getConfirmedAt()).isNotNull();

    service.cancel(booking);
    assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    assertThat(booking.getCancelledAt()).isNotNull();
    verify(repository, times(3)).save(booking);
  }
}
