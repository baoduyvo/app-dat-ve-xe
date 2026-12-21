package doan.cuoiky.nhom1.configs.scheduler;

import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.BookingRepository;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.enums.trip.TripStatus;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@RequiredArgsConstructor
public class TripStatusScheduler {

  private final TripRepository tripRepository;
  private final BookingRepository bookingRepository;

  /** Auto-complete trips after departure time has passed Runs every 1 minute */
  @Scheduled(fixedRate = 60000, initialDelay = 15000)
  @Transactional
  public void autoCompleteTrips() {
    try {
      Instant now = Instant.now();
      List<Trip> tripsToComplete = tripRepository.findTripsToComplete(now);

      if (tripsToComplete.isEmpty()) {
        return;
      }

      int successCount = processTripsCompletion(tripsToComplete);
      log.info("✅ Completed {} trips successfully", successCount);

    } catch (Exception e) {
      log.error("❌ Error in trip scheduler: {}", e.getMessage(), e);
    }
  }

  /**
   * Process list of trips and complete each one Returns the number of successfully completed trips
   */
  private int processTripsCompletion(List<Trip> trips) {
    int successCount = 0;

    for (Trip trip : trips) {
      if (safelyCompleteTrip(trip)) {
        successCount++;
      }
    }

    return successCount;
  }

  /**
   * Safely complete a single trip with error handling Returns true if successful, false if failed
   */
  private boolean safelyCompleteTrip(Trip trip) {
    try {
      completeTrip(trip);
      return true;
    } catch (Exception e) {
      log.error("❌ Failed to complete trip {}: {}", trip.getId(), e.getMessage());
      return false;
    }
  }

  /** Complete a single trip and update related bookings */
  private void completeTrip(Trip trip) {
    TripStatus oldStatus = trip.getStatus();

    trip.setStatus(TripStatus.COMPLETED);
    tripRepository.save(trip);

    log.info(
        "✅ Trip {} completed: {} → COMPLETED (Route: {}, Departure: {})",
        trip.getId(),
        oldStatus,
        trip.getRoute().getName(),
        trip.getDepartureTime());

    List<Booking> bookings = bookingRepository.findByTripId(trip.getId());

    if (!bookings.isEmpty()) {
      updateTripBookings(trip.getId(), bookings);
    }
  }

  /** Update bookings based on payment status */
  private void updateTripBookings(Long tripId, List<Booking> bookings) {
    int completedCount = 0;
    int cancelledCount = 0;

    for (Booking booking : bookings) {
      BookingStatus oldStatus = booking.getStatus();
      BookingStatus newStatus = determineBookingStatus(booking);

      if (newStatus != oldStatus) {
        booking.setStatus(newStatus);

        if (newStatus == BookingStatus.COMPLETED) {
          completedCount++;
        } else if (newStatus == BookingStatus.CANCELLED) {
          cancelledCount++;
        }
      }
    }

    bookingRepository.saveAll(bookings);

    log.info(
        "  📋 Trip {}: {} bookings ({} completed, {} cancelled)",
        tripId,
        bookings.size(),
        completedCount,
        cancelledCount);
  }

  /** Determine booking final status based on payment and current status */
  private BookingStatus determineBookingStatus(Booking booking) {
    if (booking.getStatus() == BookingStatus.COMPLETED
        || booking.getStatus() == BookingStatus.CANCELLED) {
      return booking.getStatus();
    }

    if (booking.getPaymentStatus() == TransactionStatus.PAID
        || booking.getStatus() == BookingStatus.CONFIRMED) {
      return BookingStatus.COMPLETED;
    }

    return BookingStatus.CANCELLED;
  }

  /** Cancel expired pending bookings Runs every 5 minutes */
  @Scheduled(fixedRate = 300000, initialDelay = 20000)
  @Transactional
  public void cancelExpiredBookings() {
    try {
      Instant now = Instant.now();

      List<Booking> expiredBookings =
          bookingRepository.findByStatusAndExpiresAtBefore(BookingStatus.PENDING, now);

      if (expiredBookings.isEmpty()) {
        return;
      }

      log.info("⏰ Cancelling {} expired bookings", expiredBookings.size());

      int cancelledCount = processCancelledBookings(expiredBookings);

      log.info("✅ Successfully cancelled {} bookings", cancelledCount);

    } catch (Exception e) {
      log.error("❌ Error cancelling expired bookings: {}", e.getMessage());
    }
  }

  /**
   * Process cancellation of expired bookings Returns the number of successfully cancelled bookings
   */
  private int processCancelledBookings(List<Booking> bookings) {
    int cancelledCount = 0;

    for (Booking booking : bookings) {
      if (safelyCancelBooking(booking)) {
        cancelledCount++;
      }
    }

    if (cancelledCount > 0) {
      bookingRepository.saveAll(bookings);
    }

    return cancelledCount;
  }

  /**
   * Safely cancel a single booking with error handling Returns true if successful, false if failed
   */
  private boolean safelyCancelBooking(Booking booking) {
    try {
      booking.setStatus(BookingStatus.CANCELLED);
      log.debug(
          "  ❌ Cancelled booking {} (expired at {})", booking.getId(), booking.getExpiresAt());
      return true;
    } catch (Exception e) {
      log.error("❌ Failed to cancel booking {}: {}", booking.getId(), e.getMessage());
      return false;
    }
  }
}
