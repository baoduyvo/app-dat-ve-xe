package doan.cuoiky.nhom1.configs.scheduler;

import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.seat;
import static doan.cuoiky.nhom1.support.TestFixtures.trip;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.repositories.SeatInstanceRepository;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class SeatsSchedulerTest extends MockitoTestBase {
  @Mock SeatInstanceRepository repository;
  @InjectMocks SeatsScheduler scheduler;

  @Test
  void releasesExpiredSeats() {
    Trip trip = trip(5, inHours(5));
    SeatInstance seat = seat("A1", SeatInstancesStatus.HELD, "1");
    seat.setTrip(trip);
    seat.setUser(user(1, "a@test.vn"));
    seat.setHeldUntil(inHours(-1));
    when(repository.findByStatusAndHeldUntilBefore(eq(SeatInstancesStatus.HELD), any()))
        .thenReturn(List.of(seat));
    scheduler.releaseExpiredSeats();
    assertThat(seat.getStatus()).isEqualTo(SeatInstancesStatus.AVAILABLE);
    assertThat(seat.getUser()).isNull();
    assertThat(seat.getHeldUntil()).isNull();
    assertThat(trip.getAvailableSeats()).isEqualTo(11);
    verify(repository).saveAll(List.of(seat));
  }

  @Test
  void nothingToRelease() {
    scheduler.releaseExpiredSeats();
    verify(repository, never()).saveAll(any());
  }
}
