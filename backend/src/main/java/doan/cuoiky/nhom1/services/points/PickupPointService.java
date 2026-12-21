package doan.cuoiky.nhom1.services.points;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.pagination.HeaderPaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.points.PickupPointReponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointUpdateRequestDTO;

public interface PickupPointService {
  BaseResponse<PickupPointReponseDTO> create(Integer routeId, PickupPointCreateRequestDTO request);

  BaseResponse<PickupPointReponseDTO> getById(Integer id);

  BaseResponse<PickupPointReponseDTO> update(Integer id, PickupPointUpdateRequestDTO request);

  BaseResponse<Void> delete(Integer id);

  BaseResponse<HeaderPaginationResult<RouteReponseDTO, PickupPointReponseDTO>> list(
      Integer routeId, int page, int size);
}
