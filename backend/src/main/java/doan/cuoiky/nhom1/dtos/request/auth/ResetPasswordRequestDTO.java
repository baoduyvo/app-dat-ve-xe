package doan.cuoiky.nhom1.dtos.request.auth;

import doan.cuoiky.nhom1.shared.constant.RegexPattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ResetPasswordRequestDTO {

  @NotBlank private String resetToken;

  @NotBlank(message = "{password.required}")
  @Pattern(regexp = RegexPattern.PASSWORD, message = "{password.invalid}")
  private String newPassword;

  @NotBlank private String confirmNewPassword;
}
