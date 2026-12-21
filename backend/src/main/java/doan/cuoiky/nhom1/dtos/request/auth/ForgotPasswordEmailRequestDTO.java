package doan.cuoiky.nhom1.dtos.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForgotPasswordEmailRequestDTO {

  @NotBlank(message = "{email.required}")
  @Email(message = "{email.invalid}")
  private String email;
}
