package doan.cuoiky.nhom1.services.operator;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group2.OperatorSetting;
import doan.cuoiky.nhom1.dao.repositories.OperatorSettingRepository;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorMapper;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorSettingMapper;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorSettingResponseDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorSettingsCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorSettingsUpdateRequestDTO;
import doan.cuoiky.nhom1.validator.OperationValidation;
import doan.cuoiky.nhom1.validator.OperatorSettingValidation;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j(topic = "OPERATOR-SERVICE-SETTING")
@RequiredArgsConstructor
public class OperatorSettingServiceImpl implements OperatorSettingService {
  private final OperatorSettingRepository operatorSettingRepository;

  private final OperatorSettingMapper operatorSettingMapper;
  private final OperatorMapper operatorMapper;

  private final OperationValidation operationValidation;
  private final OperatorSettingValidation operatorSettingValidation;

  @Override
  @Transactional
  public OperatorSettingResponseDTO create(OperatorSettingsCreateRequestDTO request) {
    log.info("OperatorSettingServiceImpl create ...!");
    OperatorSetting operatorSetting = operatorSettingMapper.toOperatorSetting(request);
    operatorSettingRepository.save(operatorSetting);

    Operator operator = operationValidation.validateAndGet(Long.valueOf(request.getOperatorsId()));

    OperatorSettingResponseDTO dto = operatorSettingMapper.toDto(operatorSetting);
    dto.setOperator(operatorMapper.toOperatorResponse(operator));

    return dto;
  }

  @Override
  public OperatorSettingResponseDTO getById(Integer id, Integer opId) {
    log.info("Operator Setting Service get by id and op id ...!");

    OperatorSetting operatorSetting = operatorSettingValidation.validateOperatorSettingId(id);
    OperatorSettingResponseDTO dto = operatorSettingMapper.toDto(operatorSetting);
    dto.setOperator(operatorMapper.toOperatorResponse(operatorSetting.getOperator()));

    return dto;
  }

  @Override
  @Transactional
  public OperatorSettingResponseDTO update(
      Integer id, Integer opId, OperatorSettingsUpdateRequestDTO request) {
    log.info("Operator Setting Service update by id and op id ...!");

    OperatorSetting operatorSetting = operatorSettingValidation.validateOperatorSettingId(id);
    operatorSettingMapper.toOperatorSetting(operatorSetting, request);

    OperatorSettingResponseDTO dto = operatorSettingMapper.toDto(operatorSetting);
    dto.setOperator(operatorMapper.toOperatorResponse(operatorSetting.getOperator()));

    return dto;
  }

  @Override
  public void delete(Integer id, Integer opId) {
    log.info("Operator Setting Service delete by id and op id ...!");
    OperatorSetting operatorSetting = operatorSettingValidation.validateOperatorSettingId(id);
    operatorSettingRepository.delete(operatorSetting);
  }
}
