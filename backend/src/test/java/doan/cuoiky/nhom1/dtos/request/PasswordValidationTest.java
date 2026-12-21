package doan.cuoiky.nhom1.dtos.request;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.dtos.request.auth.ChangePasswordRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.LoginRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.RegisterRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.ResetPasswordRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.UserCreateRequestDTO;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PasswordValidationTest {

  /** Những chỗ đặt mật khẩu mới */
  private static final Map<Class<?>, String> NEW_PASSWORDS =
      Map.of(
          RegisterRequestDTO.class, "password",
          UserCreateRequestDTO.class, "password",
          ChangePasswordRequestDTO.class, "newPassword",
          ResetPasswordRequestDTO.class, "newPassword");

  private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

  @ParameterizedTest
  @ValueSource(strings = {"Abcdefg1", "1bcdefgH", "Abcd1234!", "Mật khẩu A1"})
  void acceptsStrongPassword(String password) {
    NEW_PASSWORDS.forEach(
        (type, field) -> assertThat(validator.validateValue(type, field, password)).isEmpty());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "Abcdef1", // 7 ký tự
        "abcdefg1", // thiếu chữ hoa
        "ABCDEFG1", // thiếu chữ thường
        "Abcdefgh" // thiếu số
      })
  void rejectsWeakPassword(String password) {
    NEW_PASSWORDS.forEach(
        (type, field) ->
            assertThat(validator.validateValue(type, field, password))
                .as("%s: '%s'", type.getSimpleName(), password)
                .isNotEmpty());
  }

  @Test
  void oldWeakPasswordCanStillBeUsedToLogInAndToChangeIt() {
    assertThat(validator.validateValue(LoginRequestDTO.class, "password", "matkhaucu")).isEmpty();
    assertThat(validator.validateValue(ChangePasswordRequestDTO.class, "oldPassword", "matkhaucu"))
        .isEmpty();
  }
}
