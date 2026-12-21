package doan.cuoiky.nhom1.services.operator;

import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorSettingResponseDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorSettingsCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorSettingsUpdateRequestDTO;

public interface OperatorSettingService {
  OperatorSettingResponseDTO create(OperatorSettingsCreateRequestDTO request);

  OperatorSettingResponseDTO getById(Integer id, Integer opId);

  OperatorSettingResponseDTO update(
      Integer id, Integer opId, OperatorSettingsUpdateRequestDTO request);

  void delete(Integer id, Integer opId);
}
