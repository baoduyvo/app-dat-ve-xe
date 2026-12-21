package doan.cuoiky.nhom1.services.vehicle;

import doan.cuoiky.nhom1.dao.entities.group4.SeatLayoutTemplate;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.vehicle.VehicleReponseDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleUpdateRequestDTO;
import java.util.List;

public interface VehicleService {
  BaseResponse<VehicleReponseDTO> create(VehicleCreateRequestDTO request);

  BaseResponse<VehicleReponseDTO> getByIdForOperator(Long id);

  BaseResponse<VehicleReponseDTO> getById(Long id);

  BaseResponse<VehicleReponseDTO> update(Long id, VehicleUpdateRequestDTO request);

  BaseResponse<Void> delete(Long id);

  BaseResponse<List<SeatLayoutTemplate>> options();
}
