package doan.cuoiky.nhom1.services.vehicle;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.operator;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group4.Seat;
import doan.cuoiky.nhom1.dao.entities.group4.SeatLayoutTemplate;
import doan.cuoiky.nhom1.dao.entities.group4.SeatTemplate;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.repositories.SeatLayoutTemplateRepository;
import doan.cuoiky.nhom1.dao.repositories.SeatRepository;
import doan.cuoiky.nhom1.dao.repositories.SeatTemplateRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.VehicleRepository;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorMapper;
import doan.cuoiky.nhom1.dtos.mapper.seat.SeatMapper;
import doan.cuoiky.nhom1.dtos.mapper.vehicle.VehicleMapper;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleUpdateRequestDTO;
import doan.cuoiky.nhom1.shared.error.operator.VehicleErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.VehicleValidation;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

class VehicleServiceImplTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock VehicleRepository vehicleRepository;
  @Mock SeatRepository seatRepository;
  @Mock SeatLayoutTemplateRepository layoutRepository;
  @Mock SeatTemplateRepository seatTemplateRepository;
  @Mock VehicleValidation vehicleValidation;
  @Spy VehicleMapper vehicleMapper = Mappers.getMapper(VehicleMapper.class);
  @Spy OperatorMapper operatorMapper = Mappers.getMapper(OperatorMapper.class);
  @Spy SeatMapper seatMapper = Mappers.getMapper(SeatMapper.class);
  @InjectMocks VehicleServiceImpl service;

  private final Vehicle vehicle =
      Vehicle.builder().id(3L).plateNumber("51B-1").active(true).operator(operator(20)).build();

  @BeforeEach
  void login() {
    User user = user(1, "op@test.vn", "OPERATOR");
    user.setOperator(operator(20));
    loginAs(service, userRepository, user);
  }

  @Test
  void createCopiesSeatsFromTemplate() {
    when(layoutRepository.findById(4L))
        .thenReturn(Optional.of(SeatLayoutTemplate.builder().floorCount(2).totalSeats(34).build()));
    when(seatTemplateRepository.findAllByLayoutId(4L))
        .thenReturn(
            List.of(
                SeatTemplate.builder().seatNumber("A1").build(),
                SeatTemplate.builder().seatNumber("A2").build()));
    VehicleCreateRequestDTO request = new VehicleCreateRequestDTO();
    request.setPlateNumber("51B-9");
    request.setOptionId(4L);

    var data = service.create(request).getData();

    assertThat(data.getVehicle().getTotalSeats()).isEqualTo(34);
    assertThat(data.getVehicle().getFloorCount()).isEqualTo(2);
    assertThat(data.getOperator().getId()).isEqualTo(20L);
    ArgumentCaptor<Seat> seats = ArgumentCaptor.forClass(Seat.class);
    verify(seatRepository, times(2)).save(seats.capture());
    assertThat(seats.getAllValues()).extracting(Seat::getSeatNumber).containsExactly("A1", "A2");
    assertThat(seats.getAllValues()).allMatch(s -> "51B-9".equals(s.getVehicle().getPlateNumber()));
  }

  @Test
  void createRejectsUnknownLayout() {
    VehicleCreateRequestDTO request = new VehicleCreateRequestDTO();
    request.setOptionId(99L);
    assertBusinessError(
        VehicleErrorCode.VEHICLE_OPTION_NOT_FOUND.get(), () -> service.create(request));
    verifyNoInteractions(vehicleRepository, seatRepository);
  }

  @Test
  void getVehicle() {
    when(vehicleValidation.validateVehicleForOperator(3L, 20L)).thenReturn(vehicle);
    when(vehicleValidation.validateVehicle(3L)).thenReturn(vehicle);
    assertThat(service.getByIdForOperator(3L).getData().getVehicle().getId()).isEqualTo(3L);
    assertThat(service.getById(3L).getData().getVehicle().getId()).isEqualTo(3L);
  }

  @Test
  void update() {
    when(vehicleValidation.validateVehicleForOperator(3L, 20L)).thenReturn(vehicle);
    VehicleUpdateRequestDTO request = new VehicleUpdateRequestDTO();
    request.setPlateNumber("51B-2");
    service.update(3L, request);
    assertThat(vehicle.getPlateNumber()).isEqualTo("51B-2");
    assertThat(vehicle.getOperator()).isNotNull();
    verify(vehicleRepository).save(vehicle);
  }

  @Test
  void deleteIsSoft() {
    when(vehicleValidation.validateVehicleForOperator(3L, 20L)).thenReturn(vehicle);
    service.delete(3L);
    assertThat(vehicle.isDeleted()).isTrue();
    assertThat(vehicle.getActive()).isFalse();
    verify(vehicleRepository).save(vehicle);
  }

  @Test
  void options() {
    SeatLayoutTemplate layout = new SeatLayoutTemplate();
    when(layoutRepository.findAll()).thenReturn(List.of(layout));
    assertThat(service.options().getData()).containsExactly(layout);
  }
}
