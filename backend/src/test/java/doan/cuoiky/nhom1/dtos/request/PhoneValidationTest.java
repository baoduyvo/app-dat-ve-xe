package doan.cuoiky.nhom1.dtos.request;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.dtos.request.auth.RegisterRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.SendOTPRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.VerifyOTPRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.ProfileUpdateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.UserCreateRequestDTO;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class PhoneValidationTest {

  private static final Map<Class<?>, String> REQUESTS =
      Map.of(
          RegisterRequestDTO.class, "phoneNumber",
          SendOTPRequestDTO.class, "phoneNumber",
          VerifyOTPRequestDTO.class, "phoneNumber",
          ProfileUpdateRequestDTO.class, "phoneNumber",
          UserCreateRequestDTO.class, "phone");

  private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

  @ParameterizedTest
  @ValueSource(strings = {"0912345678", "0123456789"})
  void acceptsTenDigitsStartingWithZero(String phone) {
    REQUESTS.forEach(
        (type, field) -> assertThat(validator.validateValue(type, field, phone)).isEmpty());
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "091234567", // 9 số
        "09123456789", // 11 số
        "1912345678", // không bắt đầu bằng 0
        "84912345678",
        "+84912345678",
        "0912 345 678",
        "09123abc78",
        "0912345678\n"
      })
  void rejectsEverythingElse(String phone) {
    REQUESTS.forEach(
        (type, field) ->
            assertThat(validator.validateValue(type, field, phone))
                .as("%s: '%s'", type.getSimpleName(), phone)
                .isNotEmpty());
  }

  @Test
  void profileUpdateMayLeavePhoneOut() {
    assertThat(validator.validateValue(ProfileUpdateRequestDTO.class, "phoneNumber", null))
        .isEmpty();
  }
}
