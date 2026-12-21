package doan.cuoiky.nhom1.dtos.request.auth;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import doan.cuoiky.nhom1.shared.constant.RegexPattern;
import doan.cuoiky.nhom1.shared.json.EmailDeserializer;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class LoginRequestDTO {

  @NotBlank(message = "{email.required}")
  @Email(message = "{email.invalid}")
  @Schema(example = "vexeviet@gmail.com", defaultValue = "vexeviet@gmail.com")
  @JsonDeserialize(using = EmailDeserializer.class)
  private String email;

  @NotBlank(message = "{password.required}")
  @Pattern(regexp = RegexPattern.PASSWORD, message = "{password.invalid}")
  @Schema(example = "Abcd1234!", defaultValue = "Abcd1234!")
  private String password;
}
