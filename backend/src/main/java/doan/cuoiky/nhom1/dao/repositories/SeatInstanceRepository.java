package doan.cuoiky.nhom1.dao.repositories;

import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface SeatInstanceRepository extends JpaRepository<SeatInstance, Long> {

  List<SeatInstance> findByBookingId(Long bookingId);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select s from SeatInstance s where s.booking.id = :bookingId")
  List<SeatInstance> findByBookingIdForUpdate(Long bookingId);

  List<SeatInstance> findByStatusAndHeldUntilBefore(SeatInstancesStatus status, Instant heldUntil);

  List<SeatInstance> findByTripIdAndSeatNumberIn(Long tripId, List<String> seatNumbers);
}
