package doan.cuoiky.nhom1.dtos.reponse.auth;

import java.time.Instant;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TokenResponseDTO {

  private String accessToken;
  private String refreshToken;
  private Instant expires;
}
