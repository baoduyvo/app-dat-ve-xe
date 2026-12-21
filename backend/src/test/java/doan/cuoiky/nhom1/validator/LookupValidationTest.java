package doan.cuoiky.nhom1.validator;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.entities.group2.OperatorSetting;
import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.repositories.DropoffPointRepository;
import doan.cuoiky.nhom1.dao.repositories.OperatorSettingRepository;
import doan.cuoiky.nhom1.dao.repositories.PickupPointRepository;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.dao.repositories.RouteRepository;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.dao.repositories.VehicleRepository;
import doan.cuoiky.nhom1.shared.error.auth.RoleErrorCode;
import doan.cuoiky.nhom1.shared.error.operator.OperatorSettingErrorCode;
import doan.cuoiky.nhom1.shared.error.operator.VehicleErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.DropoffPointErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.PickupPointErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.RouteErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.TripErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

/** Các validator chỉ có nhiệm vụ: tìm thấy thì trả về, không thấy thì báo đúng mã lỗi. */
class LookupValidationTest extends MockitoTestBase {
  @Mock DropoffPointRepository dropoffPointRepository;
  @Mock PickupPointRepository pickupPointRepository;
  @Mock OperatorSettingRepository operatorSettingRepository;
  @Mock VehicleRepository vehicleRepository;
  @Mock TripRepository tripRepository;
  @Mock RouteRepository routeRepository;
  @Mock RoleRepository roleRepository;

  @Test
  void dropoffPoint() {
    var validation = new DropoffPointValidation(vehicleRepository, dropoffPointRepository);
    DropoffPoint point = new DropoffPoint();
    when(dropoffPointRepository.findById(1L)).thenReturn(Optional.of(point));
    assertThat(validation.validateDropoffPoint(1)).isSameAs(point);
    assertBusinessError(
        DropoffPointErrorCode.DROP_OFF_POINT_NOT_FOUND.get(),
        () -> validation.validateDropoffPoint(2));
  }

  @Test
  void pickupPoint() {
    var validation = new PickupPointValidation(vehicleRepository, pickupPointRepository);
    PickupPoint point = new PickupPoint();
    when(pickupPointRepository.findById(1L)).thenReturn(Optional.of(point));
    assertThat(validation.validatePickupPoint(1)).isSameAs(point);
    assertBusinessError(
        PickupPointErrorCode.PICKUP_NOT_FOUND.get(), () -> validation.validatePickupPoint(2));
  }

  @Test
  void operatorSetting() {
    var validation = new OperatorSettingValidation(operatorSettingRepository);
    OperatorSetting setting = new OperatorSetting();
    when(operatorSettingRepository.findById(1L)).thenReturn(Optional.of(setting));
    assertThat(validation.validateOperatorSettingId(1)).isSameAs(setting);
    assertBusinessError(
        OperatorSettingErrorCode.OPERATOR_SETTING_NOT_FOUND.get(),
        () -> validation.validateOperatorSettingId(2));
  }

  @Test
  void vehicleOfOperator() {
    var validation = new VehicleValidation(vehicleRepository);
    Vehicle vehicle = new Vehicle();
    when(vehicleRepository.findByVehicleIdAndOperatorId(1L, 9L)).thenReturn(Optional.of(vehicle));
    assertThat(validation.validateVehicleForOperator(1L, 9L)).isSameAs(vehicle);
    assertBusinessError(
        VehicleErrorCode.VEHICLE_NOT_FOUND.get(),
        () -> validation.validateVehicleForOperator(1L, 8L));
  }

  @Test
  void vehicleById() {
    var validation = new VehicleValidation(vehicleRepository);
    Vehicle vehicle = new Vehicle();
    when(vehicleRepository.findById(1L)).thenReturn(Optional.of(vehicle));
    assertThat(validation.validateVehicle(1L)).isSameAs(vehicle);
    assertBusinessError(
        VehicleErrorCode.VEHICLE_NOT_FOUND.get(), () -> validation.validateVehicle(2L));
  }

  @Test
  void tripOfOperator() {
    var validation = new TripValidation(tripRepository);
    Trip trip = new Trip();
    when(tripRepository.findByTripIdAndOperatorId(1L, 9L)).thenReturn(Optional.of(trip));
    assertThat(validation.validateVehicle(1L, 9L)).isSameAs(trip);
    assertBusinessError(
        TripErrorCode.TRIP_NOT_FOUND.get(), () -> validation.validateVehicle(1L, 8L));
  }

  @Test
  void routeById() {
    var validation = new RouteValidation(routeRepository);
    Route route = new Route();
    when(routeRepository.findByRouteId(1)).thenReturn(Optional.of(route));
    assertThat(validation.validateRoute(1)).isSameAs(route);
    assertBusinessError(RouteErrorCode.ROUTE_NOT_FOUND.get(), () -> validation.validateRoute(2));
  }

  @Test
  void roleByName() {
    var validation = new RoleValidation(roleRepository);
    Role role = new Role();
    when(roleRepository.findByRoleName("ADMIN")).thenReturn(Optional.of(role));
    assertThat(validation.validateRole("ADMIN")).isSameAs(role);
    assertBusinessError(
        RoleErrorCode.ROLE_NOT_FOUND.get(), () -> validation.validateRole("KHONG_CO"));
  }
}
