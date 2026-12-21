package doan.cuoiky.nhom1.dtos.request.auth;

import doan.cuoiky.nhom1.shared.enums.auth.SocialProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginWithSocialRequestDTO {
  @NotBlank(message = "${token.required}")
  private String token; // ID token for Google/Apple, phone number for WhatsApp

  @NotNull(message = "${provider.required}")
  private SocialProvider provider; // GOOGLE, FACEBOOK
}
