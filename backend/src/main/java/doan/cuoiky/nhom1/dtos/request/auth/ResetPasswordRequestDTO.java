package doan.cuoiky.nhom1.dtos.request.auth;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class ResetPasswordRequestDTO {

  @NotBlank private String resetToken;

  @NotBlank private String newPassword;

  @NotBlank private String confirmNewPassword;
}
