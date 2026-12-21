package doan.cuoiky.nhom1.services.seat;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.SeatInstanceRepository;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.HoldSeatsResponseDTO;
import doan.cuoiky.nhom1.dtos.websocket.SeatStatusUpdateMessage;
import doan.cuoiky.nhom1.dtos.websocket.SeatUpdateBatchMessage;
import doan.cuoiky.nhom1.services.websocket.WebSocketService;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.shared.error.booking.SeatErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatInstanceService {

  private final SeatInstanceRepository seatInstanceRepo;
  private final TripRepository tripRepo;

  private final EntityManager entityManager;

  private final WebSocketService webSocketService;

  @Transactional(isolation = Isolation.SERIALIZABLE)
  public HoldSeatsResponseDTO holdSeats(Long tripId, List<String> seatNumbers, User user) {

    // Lấy ghế với Pessimistic Lock
    List<SeatInstance> seats =
        entityManager
            .createQuery(
                "SELECT s FROM SeatInstance s "
                    + "WHERE s.trip.id = :tripId AND s.seatNumber IN :seatNumbers",
                SeatInstance.class)
            .setParameter("tripId", tripId)
            .setParameter("seatNumbers", seatNumbers)
            .setLockMode(LockModeType.PESSIMISTIC_WRITE)
            .getResultList();

    if (seats.size() != seatNumbers.size()) {
      throw new BusinessException(SeatErrorCode.SEAT_NOT_HELD.get());
    }

    // Ghế phải còn trống, hoặc đang do chính user này giữ, hoặc đã hết hạn giữ
    for (SeatInstance seat : seats) {
      if (!canBeHeldBy(seat, user)) {
        throw new BusinessException(SeatErrorCode.SEAT_NOT_AVAILABLE.get());
      }
    }

    // Ghế đang HELD đã được trừ khỏi available_seats từ lần giữ trước
    int newlyHeld =
        (int) seats.stream().filter(s -> s.getStatus() == SeatInstancesStatus.AVAILABLE).count();

    // 3. Hold ghế (15 phút)
    int holdMinutes = 15;
    long holdMillis = (long) holdMinutes * 60 * 1000;
    Instant holdUntil = Instant.now().plusMillis(holdMillis);

    for (SeatInstance seat : seats) {
      if (!user.equals(seat.getUser())) {
        // Bỏ liên kết với booking cũ đã hết hạn, tránh việc hủy booking đó làm mất ghế vừa giữ
        seat.setBooking(null);
      }
      seat.setStatus(SeatInstancesStatus.HELD);
      seat.setHeldUntil(holdUntil);
      seat.setUser(user);
    }

    seatInstanceRepo.saveAll(seats);

    // Update available_seats của trip
    Trip trip = tripRepo.findById(tripId).orElseThrow();
    trip.setAvailableSeats(trip.getAvailableSeats() - newlyHeld);
    tripRepo.save(trip);

    // Broadcast real-time update cho tất cả users
    broadcastHoldToSeatUpdates(tripId, seatNumbers, user.getEmail());

    return HoldSeatsResponseDTO.builder()
        .heldUntil(holdUntil)
        .expiresInSeconds(15 * 60)
        .seats(seatNumbers)
        .build();
  }

  private boolean canBeHeldBy(SeatInstance seat, User user) {
    if (seat.getStatus() == SeatInstancesStatus.AVAILABLE) {
      return true;
    }
    if (seat.getStatus() != SeatInstancesStatus.HELD) {
      return false;
    }
    boolean expired = seat.getHeldUntil() != null && seat.getHeldUntil().isBefore(Instant.now());
    return expired || user.equals(seat.getUser());
  }

  /** Release seats held by specific user */
  @Transactional(isolation = Isolation.SERIALIZABLE)
  public void releaseSeatsHeldByUser(Long tripId, List<String> seatNumbers, User user) {

    // Get seats with lock
    List<SeatInstance> seats =
        entityManager
            .createQuery(
                "SELECT s FROM SeatInstance s "
                    + "WHERE s.trip.id = :tripId AND s.seatNumber IN :seatNumbers",
                SeatInstance.class)
            .setParameter("tripId", tripId)
            .setParameter("seatNumbers", seatNumbers)
            .setLockMode(LockModeType.PESSIMISTIC_WRITE)
            .getResultList();

    if (seats.isEmpty()) {
      throw new BusinessException(SeatErrorCode.SEAT_NOT_FOUND.get());
    }

    // Validate all seats are HELD by this user
    for (SeatInstance seat : seats) {
      if (seat.getStatus() != SeatInstancesStatus.HELD) {
        throw new BusinessException(SeatErrorCode.SEAT_NOT_HELD.get());
      }

      if (!user.equals(seat.getUser())) {
        throw new BusinessException(SeatErrorCode.SEAT_NOT_HELD_BY_YOU.get());
      }
    }

    // Release seats
    for (SeatInstance seat : seats) {
      seat.setStatus(SeatInstancesStatus.AVAILABLE);
      seat.setHeldUntil(null);
      seat.setUser(null);
      seat.setBooking(null);
    }

    seatInstanceRepo.saveAll(seats);

    // Update trip available seats
    Trip trip = tripRepo.findById(tripId).orElseThrow();
    trip.setAvailableSeats(trip.getAvailableSeats() + seats.size());
    tripRepo.save(trip);

    log.info("Released {} seats for user {}", seats.size(), user.getEmail());
  }

  @Transactional
  public List<SeatInstance> getSeatsHeldByUser(Long tripId, List<String> seatNumbers, User user) {

    List<SeatInstance> seats = seatInstanceRepo.findByTripIdAndSeatNumberIn(tripId, seatNumbers);
    if (seats.size() != seatNumbers.size()) {
      throw new BusinessException(SeatErrorCode.SEAT_NOT_HELD.get());
    }

    for (SeatInstance seat : seats) {
      if (!SeatInstancesStatus.HELD.equals(seat.getStatus()) || !user.equals(seat.getUser())) {
        throw new BusinessException(SeatErrorCode.SEAT_NOT_HELD.get());
      }
    }

    return seats;
  }

  @Transactional
  public void assignSeatsToBooking(List<SeatInstance> seats, Booking booking) {

    for (SeatInstance seat : seats) {
      seat.setBooking(booking);
    }

    seatInstanceRepo.saveAll(seats);
  }

  @Transactional
  public void bookSeats(Booking booking) {
    List<SeatInstance> seats = seatInstanceRepo.findByBookingIdForUpdate(booking.getId());

    if (seats.isEmpty()) {
      throw new IllegalStateException("Booking has no held seats");
    }

    for (SeatInstance seat : seats) {
      if (seat.getStatus() != SeatInstancesStatus.HELD) {
        throw new IllegalStateException("Seat not held");
      }
      seat.setStatus(SeatInstancesStatus.BOOKED);
      seat.setHeldUntil(null);
    }

    seatInstanceRepo.saveAll(seats);
  }

  @Transactional
  public void releaseSeats(Booking booking) {
    List<SeatInstance> seats = seatInstanceRepo.findByBookingIdForUpdate(booking.getId());

    for (SeatInstance seat : seats) {
      // Ghế đã được scheduler trả lại (AVAILABLE) thì không cộng thêm lần nữa
      if (seat.getStatus() != SeatInstancesStatus.AVAILABLE) {
        Trip trip = seat.getTrip();
        trip.setAvailableSeats(trip.getAvailableSeats() + 1);
      }
      seat.setStatus(SeatInstancesStatus.AVAILABLE);
      seat.setBooking(null);
      seat.setUser(null);
      seat.setHeldUntil(null);
    }

    seatInstanceRepo.saveAll(seats);
  }

  // Broadcast seat held
  private void broadcastHoldToSeatUpdates(Long tripId, List<String> seatNumbers, String userEmail) {

    // Tạo heldUntil timestamp
    LocalDateTime heldUntil = LocalDateTime.now().plusMinutes(15);
    String heldUntilIso = heldUntil.atZone(ZoneOffset.UTC).toString();

    // Broadcast real-time update cho tất cả users
    List<SeatStatusUpdateMessage> seatUpdates =
        seatNumbers.stream()
            .map(
                seatNumber ->
                    SeatStatusUpdateMessage.builder()
                        .tripId(tripId)
                        .seatNumber(seatNumber)
                        .status("HELD")
                        .heldByEmail(userEmail)
                        .heldUntil(heldUntilIso)
                        .messageType("SEAT_HELD")
                        .build())
            .toList();

    SeatUpdateBatchMessage batchMessage =
        SeatUpdateBatchMessage.builder().tripId(tripId).seats(seatUpdates).action("HOLD").build();

    webSocketService.broadcastSeatBatchUpdate(tripId, batchMessage);
  }
}
