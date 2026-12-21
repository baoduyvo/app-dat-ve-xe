package doan.cuoiky.nhom1.dtos.request.auth;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import doan.cuoiky.nhom1.shared.json.EmailDeserializer;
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
  @JsonDeserialize(using = EmailDeserializer.class)
  private String email;
}
