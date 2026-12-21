package doan.cuoiky.nhom1.services.booking;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.BookingRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BookingService {

  private final BookingRepository bookingRepo;

  @Transactional(readOnly = true)
  public Booking getBookingOrThrow(Long id) {

    return bookingRepo
        .findById(id)
        .orElseThrow(() -> new BusinessException(BookingErrorCode.BOOKING_NOT_FOUND.get()));
  }

  @Transactional
  public void saveBooking(Booking booking) {
    bookingRepo.save(booking);
  }

  @Transactional
  public void confirm(Booking booking) {

    booking.setStatus(BookingStatus.CONFIRMED);
    booking.setPaymentStatus(TransactionStatus.PAID);
    booking.setConfirmedAt(Instant.now());

    bookingRepo.save(booking);
  }

  @Transactional
  public void cancel(Booking booking) {

    booking.setStatus(BookingStatus.CANCELLED);
    booking.setCancelledAt(Instant.now());

    bookingRepo.save(booking);
  }
}
