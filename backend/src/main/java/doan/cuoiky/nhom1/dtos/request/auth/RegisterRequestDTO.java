package doan.cuoiky.nhom1.dtos.request.auth;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import doan.cuoiky.nhom1.shared.constant.RegexPattern;
import doan.cuoiky.nhom1.shared.json.EmailDeserializer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequestDTO {

  @NotBlank(message = "${email.required}")
  @Email(message = "${email.invalid}")
  @JsonDeserialize(using = EmailDeserializer.class)
  private String email;

  @NotBlank(message = "{password.required}")
  @Pattern(regexp = RegexPattern.PASSWORD, message = "{password.invalid}")
  private String password;

  @NotBlank(message = "${fullName.required}")
  private String fullName;

  @NotBlank(message = "{phone.required}")
  @Pattern(regexp = RegexPattern.PHONE, message = "{phone.invalid}")
  private String phoneNumber;

  @NotBlank(message = "${confirmPassword.required}")
  private String confirmPassword;

  /** Chỉ cần gửi sau khi API trả về lỗi AUTH.040. */
  @Size(max = 4096, message = "{captcha.invalid}")
  private String captchaToken;
}
