package doan.cuoiky.nhom1.configs.scheduler;

import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.repositories.SeatInstanceRepository;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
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
public class SeatsScheduler {

  private final SeatInstanceRepository seatInstanceRepository;

  @Scheduled(fixedRate = 60000) // Chạy mỗi 1 phút
  @Transactional
  public void releaseExpiredSeats() {
    Instant now = Instant.now();

    List<SeatInstance> expiredSeats =
        seatInstanceRepository.findByStatusAndHeldUntilBefore(SeatInstancesStatus.HELD, now);

    if (!expiredSeats.isEmpty()) {
      expiredSeats.forEach(
          seat -> {
            seat.setStatus(SeatInstancesStatus.AVAILABLE);
            seat.setUser(null);
            seat.setHeldUntil(null);

            // Update trip available_seats
            Trip trip = seat.getTrip();
            trip.setAvailableSeats(trip.getAvailableSeats() + 1);
          });

      seatInstanceRepository.saveAll(expiredSeats);
    }
  }
}
