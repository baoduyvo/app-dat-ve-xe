package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import doan.cuoiky.nhom1.dao.repositories.PickupPointRepository;
import doan.cuoiky.nhom1.dao.repositories.VehicleRepository;
import doan.cuoiky.nhom1.shared.error.trip.PickupPointErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PickupPointValidation {
  private final VehicleRepository vehicleRepository;
  private final PickupPointRepository pickupPointRepository;

  public PickupPoint validatePickupPoint(Integer id) {
    return pickupPointRepository
        .findById(Long.valueOf(id))
        .orElseThrow(() -> new BusinessException(PickupPointErrorCode.PICKUP_NOT_FOUND.get()));
  }
}
