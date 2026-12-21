package doan.cuoiky.nhom1.services.operator;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PaginationResult;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorUpdateRequestDTO;
import org.springframework.web.multipart.MultipartFile;

public interface OperatorService {
  BaseResponse<OperatorResponseDTO> register(OperatorCreateRequestDTO request, MultipartFile file);

  BaseResponse<OperatorResponseDTO> getById(Long id);

  BaseResponse<OperatorResponseDTO> updateVerifyOperator(Long id);

  BaseResponse<OperatorResponseDTO> update(Long id, OperatorUpdateRequestDTO request);

  BaseResponse<Void> delete(Long id);

  BaseResponse<PaginationResult<OperatorResponseDTO>> list(int page, int size);

  BaseResponse<OperatorResponseDTO.OperatorSettingsResponse> getSettingsById(Long id);

  BaseResponse<OperatorResponseDTO.VehiclesResponse> getVehicles();

  BaseResponse<OperatorResponseDTO.TripsResponse> getTrips();

  BaseResponse<OperatorResponseDTO.OperatorRevenueResponseDTO> getDashboardOverview();

  Operator getOperatorOrThrow(Long operatorId);

  Operator getOperatorByUserIdOrThrow(Long userId);
}
