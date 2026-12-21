package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.repositories.VehicleRepository;
import doan.cuoiky.nhom1.shared.error.operator.VehicleErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VehicleValidation {
  private final VehicleRepository vehicleRepository;

  public Vehicle validateVehicleForOperator(Long id, Long opId) {
    return vehicleRepository
        .findByVehicleIdAndOperatorId(id, opId)
        .orElseThrow(() -> new BusinessException(VehicleErrorCode.VEHICLE_NOT_FOUND.get()));
  }

  public Vehicle validateVehicle(Long id) {
    return vehicleRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(VehicleErrorCode.VEHICLE_NOT_FOUND.get()));
  }
}
