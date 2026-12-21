package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.repositories.OperatorRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.nhom1.shared.error.operator.OperatorErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OperationValidation {

  private final OperatorRepository operatorRepository;
  private final UserRepository userRepository;

  public void validateCreateOperator(OperatorCreateRequestDTO req) {
    validateName(req.getName());
    validateSlug(req.getSlug());
  }

  public void validateName(String name) {
    if (operatorRepository.existsByName(name)) {
      throw new BusinessException(OperatorErrorCode.OPERATOR_NAME_EXISTS.get());
    }
  }

  public void validateSlug(String slug) {
    if (operatorRepository.existsBySlug(slug)) {
      throw new BusinessException(OperatorErrorCode.OPERATOR_SLUG_EXISTS.get());
    }
  }

  public Operator validateAndGet(Long id) {
    return operatorRepository
        .findById(id)
        .orElseThrow(() -> new BusinessException(OperatorErrorCode.OPERATOR_NOT_FOUND.get()));
  }

  public Operator validateUserIdAndGet(Long id) {
    return operatorRepository
        .findOperatorByUserId(id)
        .orElseThrow(() -> new BusinessException(OperatorErrorCode.OPERATOR_NOT_FOUND.get()));
  }
}
