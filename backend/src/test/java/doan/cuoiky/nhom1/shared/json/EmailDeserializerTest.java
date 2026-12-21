package doan.cuoiky.nhom1.shared.json;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.dtos.request.auth.ForgotPasswordEmailRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.LoginRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.RegisterRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.ResendVerificationEmailRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.VerifyOTPRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.UserCreateRequestDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EmailDeserializerTest {

  private final ObjectMapper mapper = new ObjectMapper();

  @ParameterizedTest
  @ValueSource(
      classes = {
        RegisterRequestDTO.class,
        LoginRequestDTO.class,
        ForgotPasswordEmailRequestDTO.class,
        ResendVerificationEmailRequestDTO.class,
        VerifyOTPRequestDTO.class,
        UserCreateRequestDTO.class
      })
  void normalizesEmailInEveryRequest(Class<?> type) throws Exception {
    Object request = mapper.readValue("{\"email\":\" A@X.com \"}", type);
    assertThat(request).extracting("email").isEqualTo("a@x.com");
  }

  @Test
  void keepsMissingEmailEmptyAndPasswordUntouched() throws Exception {
    LoginRequestDTO request =
        mapper.readValue("{\"email\":null,\"password\":\"Abcd1234!\"}", LoginRequestDTO.class);
    assertThat(request.getEmail()).isNull();
    assertThat(request.getPassword()).isEqualTo("Abcd1234!");
  }
}
