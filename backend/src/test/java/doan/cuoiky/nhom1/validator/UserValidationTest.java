package doan.cuoiky.nhom1.validator;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserValidationTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock PasswordEncoder passwordEncoder;
  @InjectMocks UserValidation validation;

  @Test
  void newEmailAndPhoneAreAccepted() {
    assertThatCode(
            () -> {
              validation.validateEmail("a@test.vn");
              validation.validatePhone("0900000001");
              validation.validateAccount("0900000001");
            })
        .doesNotThrowAnyException();
  }

  @Test
  void existingEmailIsRejected() {
    when(userRepository.existsByEmail("a@test.vn")).thenReturn(true);
    assertThatThrownBy(() -> validation.validateEmail("a@test.vn"))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void existingPhoneIsRejected() {
    when(userRepository.existsByPhoneNumber("0900000001")).thenReturn(true);
    assertThatThrownBy(() -> validation.validatePhone("0900000001"))
        .isInstanceOf(BusinessException.class);
    assertThatThrownBy(() -> validation.validateAccount("0900000001"))
        .isInstanceOf(BusinessException.class);
  }

  @Test
  void currentPasswordMustMatch() {
    User user = user(1, "a@test.vn");
    when(passwordEncoder.matches("dung", "hash-1")).thenReturn(true);
    assertThatCode(() -> validation.validateCurrentPassword(user, "dung"))
        .doesNotThrowAnyException();
    assertBusinessError(
        UserErrorCode.PASSWORD_INCORRECT.get(),
        () -> validation.validateCurrentPassword(user, "sai"));
  }

  @Test
  void findsUserByEmailOrFails() {
    User user = user(1, "a@test.vn");
    when(userRepository.findUserByEmail("a@test.vn")).thenReturn(Optional.of(user));
    assertThat(validation.validateAndGetUserByEmail("a@test.vn")).isSameAs(user);
    assertBusinessError(
        UserErrorCode.USER_NOT_FOUND.get(),
        () -> validation.validateAndGetUserByEmail("b@test.vn"));
  }

  @Test
  void findsUserByUuidOrFails() {
    User user = user(1, "a@test.vn");
    when(userRepository.findByUuid(user.getUuid())).thenReturn(Optional.of(user));
    assertThat(validation.validateAndGetUserByUuid(user.getUuid())).isSameAs(user);
    assertBusinessError(
        UserErrorCode.USER_NOT_FOUND.get(),
        () -> validation.validateAndGetUserByUuid(new UUID(9, 9)));
  }

  @Test
  void accountMustBeVerifiedActiveAndNotDeleted() {
    User user = user(1, "a@test.vn");
    assertThatCode(() -> validation.validateUserIsEmailIsActiveIsDeleted(user))
        .doesNotThrowAnyException();

    user.markDeleted();
    assertBusinessError(
        UserErrorCode.USER_INACTIVE.get(),
        () -> validation.validateUserIsEmailIsActiveIsDeleted(user));
    user.setIsActive(false);
    assertBusinessError(
        UserErrorCode.USER_INACTIVE.get(),
        () -> validation.validateUserIsEmailIsActiveIsDeleted(user));
    user.setEmailVerified(false);
    assertBusinessError(
        UserErrorCode.EMAIL_NOT_VERIFIED.get(),
        () -> validation.validateUserIsEmailIsActiveIsDeleted(user));
  }
}
