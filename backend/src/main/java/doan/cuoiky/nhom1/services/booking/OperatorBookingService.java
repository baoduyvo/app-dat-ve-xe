package doan.cuoiky.nhom1.services.booking;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.BookingRepository;
import doan.cuoiky.nhom1.dao.specifications.OperatorBookingSpecification;
import doan.cuoiky.nhom1.dtos.request.operator_booking.OperatorBookingSearchRequestDTO;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperatorBookingService {

  private final BookingRepository bookingRepository;

  @Transactional(readOnly = true)
  public Booking getBookingOrThrow(Long bookingId) {
    return bookingRepository
        .findById(bookingId)
        .orElseThrow(() -> new BusinessException(BookingErrorCode.BOOKING_NOT_FOUND.get()));
  }

  @Transactional(readOnly = true)
  public Page<Booking> getOperatorBookings(
      Long operatorId, OperatorBookingSearchRequestDTO request) {

    Specification<Booking> spec =
        OperatorBookingSpecification.builder()
            .withOperator(operatorId)
            .build()
            .and(request.specification());

    return bookingRepository.findAll(spec, request.pageable());
  }

  @Transactional(readOnly = true)
  public List<Booking> getOperatorBookingsByTrip(Long operatorId, Long tripId) {
    return bookingRepository.findByOperatorIdAndTripId(operatorId, tripId);
  }

  @Transactional(readOnly = true)
  public Booking getOperatorBookingDetail(Long operatorId, Long bookingId) {
    Booking booking = getBookingOrThrow(bookingId);

    // Verify that this booking belongs to operator's trip
    if (!booking.getTrip().getOperator().getId().equals(operatorId)) {
      throw new BusinessException(BookingErrorCode.BOOKING_ACCESS_DENIED.get());
    }

    return booking;
  }

  @Transactional(readOnly = true)
  public Object[] getOperatorBookingStatistics(Long operatorId, Instant fromDate, Instant toDate) {
    return bookingRepository.getOperatorBookingStatistics(operatorId, fromDate, toDate);
  }
}
