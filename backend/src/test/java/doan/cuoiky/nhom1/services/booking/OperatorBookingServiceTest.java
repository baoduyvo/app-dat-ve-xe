package doan.cuoiky.nhom1.services.booking;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.BookingRepository;
import doan.cuoiky.nhom1.dtos.request.operator_booking.OperatorBookingSearchRequestDTO;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

class OperatorBookingServiceTest extends MockitoTestBase {
  @Mock BookingRepository repository;
  @InjectMocks OperatorBookingService service;

  private final Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);

  @Test
  void onlyOwnerOperatorCanSeeDetail() {
    when(repository.findById(1L)).thenReturn(Optional.of(booking));
    assertThat(service.getOperatorBookingDetail(20L, 1L)).isSameAs(booking);
    assertBusinessError(
        BookingErrorCode.BOOKING_ACCESS_DENIED.get(),
        () -> service.getOperatorBookingDetail(21L, 1L));
    assertBusinessError(
        BookingErrorCode.BOOKING_NOT_FOUND.get(), () -> service.getOperatorBookingDetail(20L, 9L));
  }

  @Test
  void delegatesQueries() {
    var page = new PageImpl<>(List.of(booking));
    Object[] stats = {1L};
    when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
    when(repository.findByOperatorIdAndTripId(20L, 5L)).thenReturn(List.of(booking));
    when(repository.getOperatorBookingStatistics(20L, Instant.EPOCH, Instant.MAX))
        .thenReturn(stats);
    assertThat(service.getOperatorBookings(20L, new OperatorBookingSearchRequestDTO()))
        .isSameAs(page);
    assertThat(service.getOperatorBookingsByTrip(20L, 5L)).containsExactly(booking);
    assertThat(service.getOperatorBookingStatistics(20L, Instant.EPOCH, Instant.MAX))
        .isSameAs(stats);
  }
}
