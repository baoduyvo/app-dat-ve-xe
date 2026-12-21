package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.shared.error.trip.TripErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TripValidation {
  private final TripRepository tripRepository;

  public Trip validateVehicle(Long id, Long opId) {
    return tripRepository
        .findByTripIdAndOperatorId(id, opId)
        .orElseThrow(() -> new BusinessException(TripErrorCode.TRIP_NOT_FOUND.get()));
  }
}
