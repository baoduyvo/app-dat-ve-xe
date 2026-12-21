package doan.cuoiky.nhom1.services.operator;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.operator;
import static doan.cuoiky.nhom1.support.TestFixtures.trip;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group2.OperatorSetting;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.repositories.OperatorRepository;
import doan.cuoiky.nhom1.dao.repositories.OperatorSettingRepository;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.VehicleRepository;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorMapper;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorSettingMapper;
import doan.cuoiky.nhom1.dtos.mapper.trip.TripMapper;
import doan.cuoiky.nhom1.dtos.mapper.vehicle.VehicleMapper;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorRevenueProjection;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorUpdateRequestDTO;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import doan.cuoiky.nhom1.shared.error.operator.OperatorErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.OperationValidation;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

class OperatorServiceImplTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock OperatorRepository operatorRepository;
  @Mock OperatorSettingRepository operatorSettingRepository;
  @Mock VehicleRepository vehicleRepository;
  @Mock TripRepository tripRepository;
  @Mock OperationValidation operationValidation;
  @Spy OperatorMapper operatorMapper = Mappers.getMapper(OperatorMapper.class);

  @Spy OperatorSettingMapper operatorSettingMapper = Mappers.getMapper(OperatorSettingMapper.class);

  @Spy VehicleMapper vehicleMapper = Mappers.getMapper(VehicleMapper.class);
  @Spy TripMapper tripMapper = Mappers.getMapper(TripMapper.class);
  @InjectMocks OperatorServiceImpl service;

  private final Operator operator = operator(20);

  @BeforeEach
  void login() {
    User user = user(1, "op@test.vn", "OPERATOR");
    user.setOperator(operator);
    loginAs(service, userRepository, user);
  }

  @Test
  void registerWaitsForVerification() {
    operator.setIsActive(true);
    OperatorCreateRequestDTO request = new OperatorCreateRequestDTO();
    request.setName("Nha xe A");
    request.setCity("Da Lat");

    var response = service.register(request, null);

    assertThat(operator.getName()).isEqualTo("Nha xe A");
    assertThat(operator.getAddress().getCity()).isEqualTo("Da Lat");
    assertThat(operator.getIsActive()).isFalse();
    assertThat(operator.getVerificationStatus()).isEqualTo("PENDING");
    assertThat(response.getData().getOperator().getName()).isEqualTo("Nha xe A");
    verify(operatorRepository).save(operator);
  }

  @Test
  void getById() {
    when(operationValidation.validateAndGet(20L)).thenReturn(operator);
    assertThat(service.getById(20L).getData().getOperator().getId()).isEqualTo(20L);
  }

  @Test
  void verifyActivatesOperator() {
    when(operationValidation.validateAndGet(20L)).thenReturn(operator);
    service.updateVerifyOperator(20L);
    assertThat(operator.getIsActive()).isTrue();
    verify(operatorRepository).save(operator);
  }

  @Test
  void verifyAlsoMarksOperatorApproved() {
    operator.setVerificationStatus("PENDING");
    when(operationValidation.validateAndGet(20L)).thenReturn(operator);
    service.updateVerifyOperator(20L);
    assertThat(operator.getVerificationStatus()).isEqualTo("APPROVED");
  }

  @Test
  void updateKeepsFieldsThatAreNotSent() {
    operator.setSlug("cu");
    when(operationValidation.validateAndGet(20L)).thenReturn(operator);
    OperatorUpdateRequestDTO request = new OperatorUpdateRequestDTO();
    request.setName("Ten moi");
    service.update(20L, request);
    assertThat(operator.getName()).isEqualTo("Ten moi");
    assertThat(operator.getSlug()).isEqualTo("cu");
    verify(operatorRepository).save(operator);
  }

  @Test
  void deleteIsSoft() {
    when(operationValidation.validateAndGet(20L)).thenReturn(operator);
    assertThat(service.delete(20L).getMessage()).isEqualTo(MessageConst.DELETE_SUCCESS);
    assertThat(operator.isDeleted()).isTrue();
    verify(operatorRepository, never()).delete(any(Operator.class));
  }

  @Test
  void listReturnsPageData() {
    when(operatorRepository.findAll(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(operator), PageRequest.of(1, 10), 25));
    var result = service.list(1, 10).getData();
    assertThat(result.getData()).hasSize(1);
    assertThat(result.getPageableData().getPageNumber()).isEqualTo(2);
    assertThat(result.getPageableData().getPageSize()).isEqualTo(10);
  }

  @Test
  void listReportsTotalPagesAndTotalRecords() {
    when(operatorRepository.findAll(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(operator), PageRequest.of(1, 10), 25));
    var paging = service.list(1, 10).getData().getPageableData();
    assertThat(paging.getTotalPage()).isEqualTo(3);
    assertThat(paging.getTotalRecord()).isEqualTo(25);
  }

  @Test
  void settingsOfOperator() {
    when(operationValidation.validateAndGet(20L)).thenReturn(operator);
    when(operatorSettingRepository.findByOperatorSettingOperatorId(20L))
        .thenReturn(List.of(OperatorSetting.builder().id(1L).cancellationHoursBefore(6).build()));
    var data = service.getSettingsById(20L).getData();
    assertThat(data.getOperator().getId()).isEqualTo(20L);
    assertThat(data.getSettings()).extracting("cancellationHoursBefore").containsExactly(6);
  }

  @Test
  void vehiclesAndTripsOfCurrentOperator() {
    when(vehicleRepository.findByVehicleOperatorId(20L))
        .thenReturn(List.of(Vehicle.builder().id(3L).plateNumber("51B-1").build()));
    when(tripRepository.findByTripOperatorId(20L)).thenReturn(List.of(trip(5, inHours(1))));
    assertThat(service.getVehicles().getData().getVehicles())
        .extracting("plateNumber")
        .containsExactly("51B-1");
    assertThat(service.getTrips().getData().getTrips()).extracting("id").containsExactly(5L);
  }

  @Test
  void dashboardReturnsRevenue() {
    when(operationValidation.validateUserIdAndGet(1L)).thenReturn(operator);
    OperatorRevenueProjection revenue = mock(OperatorRevenueProjection.class);
    when(revenue.getTotalRevenue()).thenReturn(new BigDecimal("5000000"));
    when(operatorRepository.getRevenue(20L)).thenReturn(revenue);
    assertThat(service.getDashboardOverview().getData().getTotalRevenue())
        .isEqualByComparingTo("5000000");
  }

  @Test
  void dashboardWithoutRevenueReturnsZeros() {
    when(operationValidation.validateUserIdAndGet(1L)).thenReturn(operator);
    var response = service.getDashboardOverview();
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getData()).isNotNull();
    assertThat(response.getData().getTotalRevenue()).isZero();
  }

  @Test
  void findsOperatorOrFails() {
    when(operatorRepository.findById(20L)).thenReturn(Optional.of(operator));
    when(operatorRepository.findByUserId(1L)).thenReturn(Optional.of(operator));
    assertThat(service.getOperatorOrThrow(20L)).isSameAs(operator);
    assertThat(service.getOperatorByUserIdOrThrow(1L)).isSameAs(operator);
    assertBusinessError(
        OperatorErrorCode.OPERATOR_NOT_FOUND.get(), () -> service.getOperatorOrThrow(99L));
    assertBusinessError(
        OperatorErrorCode.OPERATOR_NOT_FOUND.get(), () -> service.getOperatorByUserIdOrThrow(99L));
  }
}
