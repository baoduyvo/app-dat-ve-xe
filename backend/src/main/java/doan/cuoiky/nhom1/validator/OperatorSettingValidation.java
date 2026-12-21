package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group2.OperatorSetting;
import doan.cuoiky.nhom1.dao.repositories.OperatorSettingRepository;
import doan.cuoiky.nhom1.shared.error.operator.OperatorSettingErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OperatorSettingValidation {

  private final OperatorSettingRepository operatorSettingRepository;

  public OperatorSetting validateOperatorSettingId(Integer id) {
    return operatorSettingRepository
        .findById(Long.valueOf(id))
        .orElseThrow(
            () -> new BusinessException(OperatorSettingErrorCode.OPERATOR_SETTING_NOT_FOUND.get()));
  }
}
