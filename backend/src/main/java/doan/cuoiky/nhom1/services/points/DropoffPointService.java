package doan.cuoiky.nhom1.services.points;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.pagination.HeaderPaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.points.DropoffPointReponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.request.points.DropoffCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.points.DropoffUpdateRequestDTO;

public interface DropoffPointService {
  BaseResponse<DropoffPointReponseDTO> create(Integer routeId, DropoffCreateRequestDTO request);

  BaseResponse<DropoffPointReponseDTO> getById(Integer id);

  BaseResponse<DropoffPointReponseDTO> update(Integer id, DropoffUpdateRequestDTO request);

  BaseResponse<Void> delete(Integer id);

  BaseResponse<HeaderPaginationResult<RouteReponseDTO, DropoffPointReponseDTO>> list(
      Integer routeId, int page, int size);
}
