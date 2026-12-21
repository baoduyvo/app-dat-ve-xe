package doan.cuoiky.nhom1.dtos.reponse.user;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialUserResponseDTO {

  private String provider;
  private String providerUserId;
  private String email;
  private String name;
  private String avatarUrl;
  private String accessToken;
  private String refreshToken;
  private Instant expiresAt;
}
