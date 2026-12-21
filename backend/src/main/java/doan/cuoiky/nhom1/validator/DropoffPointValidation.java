package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import doan.cuoiky.nhom1.dao.repositories.DropoffPointRepository;
import doan.cuoiky.nhom1.dao.repositories.VehicleRepository;
import doan.cuoiky.nhom1.shared.error.trip.DropoffPointErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DropoffPointValidation {
  private final VehicleRepository vehicleRepository;
  private final DropoffPointRepository dropoffPointRepository;

  public DropoffPoint validateDropoffPoint(Integer id) {
    return dropoffPointRepository
        .findById(Long.valueOf(id))
        .orElseThrow(
            () -> new BusinessException(DropoffPointErrorCode.DROP_OFF_POINT_NOT_FOUND.get()));
  }
}
