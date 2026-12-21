package doan.cuoiky.nhom1.configs.scheduler;

import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.trip;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.BookingRepository;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.enums.trip.TripStatus;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class TripStatusSchedulerTest extends MockitoTestBase {
  @Mock TripRepository tripRepository;
  @Mock BookingRepository bookingRepository;
  @InjectMocks TripStatusScheduler scheduler;

  @ParameterizedTest(name = "{0}/{1} -> {2}")
  @CsvSource({
    "CONFIRMED,PAID,COMPLETED",
    "CONFIRMED,UNPAID,COMPLETED",
    "PENDING,PAID,COMPLETED",
    "PENDING,UNPAID,CANCELLED",
    "CANCELLED,PAID,CANCELLED",
    "COMPLETED,PAID,COMPLETED"
  })
  void finishedTripClosesItsBookings(
      BookingStatus before, TransactionStatus payment, BookingStatus after) {
    Trip trip = trip(5, inHours(-10));
    Booking booking = booking(1, before, payment);
    when(tripRepository.findTripsToComplete(any())).thenReturn(List.of(trip));
    when(bookingRepository.findByTripId(5L)).thenReturn(List.of(booking));
    scheduler.autoCompleteTrips();
    assertThat(trip.getStatus()).isEqualTo(TripStatus.COMPLETED);
    assertThat(booking.getStatus()).isEqualTo(after);
    verify(bookingRepository).saveAll(List.of(booking));
  }

  @Test
  void oneBrokenTripDoesNotStopTheOthers() {
    Trip broken = trip(1, inHours(-10));
    Trip fine = trip(2, inHours(-10));
    when(tripRepository.findTripsToComplete(any())).thenReturn(List.of(broken, fine));
    when(tripRepository.save(broken)).thenThrow(new IllegalStateException());
    scheduler.autoCompleteTrips();
    verify(tripRepository).save(fine);
    assertThat(fine.getStatus()).isEqualTo(TripStatus.COMPLETED);
  }

  @Test
  void expiredPendingBookingsAreCancelled() {
    Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
    when(bookingRepository.findByStatusAndExpiresAtBefore(eq(BookingStatus.PENDING), any()))
        .thenReturn(List.of(booking));
    scheduler.cancelExpiredBookings();
    assertThat(booking.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    verify(bookingRepository).saveAll(List.of(booking));
  }

  @Test
  void nothingToDo() {
    scheduler.autoCompleteTrips();
    scheduler.cancelExpiredBookings();
    verify(tripRepository, never()).save(any());
    verify(bookingRepository, never()).saveAll(any());
  }

  @Test
  void databaseErrorsDoNotEscape() {
    when(tripRepository.findTripsToComplete(any())).thenThrow(new IllegalStateException());
    when(bookingRepository.findByStatusAndExpiresAtBefore(any(), any()))
        .thenThrow(new IllegalStateException());
    assertThatCode(
            () -> {
              scheduler.autoCompleteTrips();
              scheduler.cancelExpiredBookings();
            })
        .doesNotThrowAnyException();
  }
}
