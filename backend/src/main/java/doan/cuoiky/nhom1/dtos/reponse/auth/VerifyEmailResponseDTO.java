package doan.cuoiky.nhom1.dtos.reponse.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerifyEmailResponseDTO {

  private boolean emailVerified;
  private String accessToken;
  private String refreshToken;
}
