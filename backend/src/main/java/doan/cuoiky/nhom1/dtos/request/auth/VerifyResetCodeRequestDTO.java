package doan.cuoiky.nhom1.dtos.request.auth;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import doan.cuoiky.nhom1.shared.constant.RegexPattern;
import doan.cuoiky.nhom1.shared.json.EmailDeserializer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyResetCodeRequestDTO {

  @NotBlank(message = "{email.required}")
  @Email(message = "{email.invalid}")
  @JsonDeserialize(using = EmailDeserializer.class)
  private String email;

  @NotBlank(message = "{otp.required}")
  @Size(min = 6, max = 6, message = "{otp.length}")
  @Pattern(regexp = RegexPattern.OTP, message = "{otp.invalid}")
  private String code;
}
