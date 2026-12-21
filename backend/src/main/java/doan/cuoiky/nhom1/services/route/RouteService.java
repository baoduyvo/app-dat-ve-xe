package doan.cuoiky.nhom1.services.route;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.SearchLocationResponse;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.request.route.RouteCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.route.RouteUpdateRequestDTO;
import java.util.List;

public interface RouteService {

  BaseResponse<RouteReponseDTO> create(RouteCreateRequestDTO request);

  BaseResponse<RouteReponseDTO> getById(Integer id);

  BaseResponse<PaginationResult<RouteReponseDTO>> list(int page, int size);

  BaseResponse<Void> delete(Integer id);

  BaseResponse<RouteReponseDTO> update(Integer id, RouteUpdateRequestDTO request);

  BaseResponse<List<SearchLocationResponse>> getsFromProvince(String keyword);

  BaseResponse<List<SearchLocationResponse>> getsToProvince(String keyword);

  BaseResponse<List<RouteReponseDTO.NameProvinceResponse>> getsProvincePopular();
}
