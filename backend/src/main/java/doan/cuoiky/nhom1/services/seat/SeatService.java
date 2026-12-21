package doan.cuoiky.nhom1.services.seat;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatReponseDTO;
import java.util.List;

public interface SeatService {
  BaseResponse<List<SeatReponseDTO>> getListSeatsByVehicleId(Long vehicleId);
}
