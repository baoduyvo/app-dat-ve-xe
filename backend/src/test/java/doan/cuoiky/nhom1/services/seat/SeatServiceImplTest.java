package doan.cuoiky.nhom1.services.seat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group4.Seat;
import doan.cuoiky.nhom1.dao.repositories.SeatRepository;
import doan.cuoiky.nhom1.dtos.mapper.seat.SeatMapper;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

class SeatServiceImplTest extends MockitoTestBase {
  @Mock SeatRepository repository;
  @Spy SeatMapper mapper = Mappers.getMapper(SeatMapper.class);
  @InjectMocks SeatServiceImpl service;

  @Test
  void listsSeatsOfVehicle() {
    when(repository.getSeatsByVehicleId(3L))
        .thenReturn(List.of(Seat.builder().seatNumber("A1").build()));
    var data = service.getListSeatsByVehicleId(3L).getData();
    assertThat(data).hasSize(1);
    assertThat(data.get(0).getSeat().getSeatNumber()).isEqualTo("A1");
  }
}
