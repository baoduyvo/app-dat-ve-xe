package doan.cuoiky.nhom1.dtos.request.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResendVerificationEmailRequestDTO {

  @NotBlank(message = "${email.required}")
  @Email(message = "${email.invalid}")
  private String email;
}
