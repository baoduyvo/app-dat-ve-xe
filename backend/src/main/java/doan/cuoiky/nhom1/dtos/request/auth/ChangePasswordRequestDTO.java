package doan.cuoiky.nhom1.dtos.request.auth;

import doan.cuoiky.nhom1.shared.constant.RegexPattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ChangePasswordRequestDTO {

  @NotBlank(message = "${password.required}")
  @Pattern(regexp = RegexPattern.PASSWORD, message = "${password.pattern}")
  private String oldPassword;

  @NotBlank(message = "${password.required}")
  @Pattern(regexp = RegexPattern.PASSWORD, message = "${password.pattern}")
  private String newPassword;

  @NotBlank(message = "${password.required}")
  private String confirmPassword;
}
