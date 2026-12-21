package doan.cuoiky.nhom1.validator;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.operator;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.repositories.OperatorRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.nhom1.shared.error.operator.OperatorErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class OperationValidationTest extends MockitoTestBase {
  @Mock OperatorRepository operatorRepository;
  @Mock UserRepository userRepository;
  @InjectMocks OperationValidation validation;

  @Test
  void createOperatorPassesWhenNameAndSlugAreFree() {
    assertThatCode(() -> validation.validateCreateOperator(request())).doesNotThrowAnyException();
  }

  @Test
  void createOperatorRejectsDuplicateName() {
    when(operatorRepository.existsByName("Phuong Trang")).thenReturn(true);
    assertBusinessError(
        OperatorErrorCode.OPERATOR_NAME_EXISTS.get(),
        () -> validation.validateCreateOperator(request()));
  }

  @Test
  void createOperatorRejectsDuplicateSlug() {
    when(operatorRepository.existsBySlug("phuong-trang")).thenReturn(true);
    assertBusinessError(
        OperatorErrorCode.OPERATOR_SLUG_EXISTS.get(),
        () -> validation.validateCreateOperator(request()));
  }

  @Test
  void findsOperatorByIdOrFails() {
    Operator operator = operator(1);
    when(operatorRepository.findById(1L)).thenReturn(Optional.of(operator));
    assertThat(validation.validateAndGet(1L)).isSameAs(operator);
    assertBusinessError(
        OperatorErrorCode.OPERATOR_NOT_FOUND.get(), () -> validation.validateAndGet(2L));
  }

  @Test
  void findsOperatorByUserIdOrFails() {
    Operator operator = operator(1);
    when(operatorRepository.findOperatorByUserId(7L)).thenReturn(Optional.of(operator));
    assertThat(validation.validateUserIdAndGet(7L)).isSameAs(operator);
    assertBusinessError(
        OperatorErrorCode.OPERATOR_NOT_FOUND.get(), () -> validation.validateUserIdAndGet(8L));
  }

  private static OperatorCreateRequestDTO request() {
    OperatorCreateRequestDTO request = new OperatorCreateRequestDTO();
    request.setName("Phuong Trang");
    request.setSlug("phuong-trang");
    return request;
  }
}
