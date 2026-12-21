package doan.cuoiky.nhom1.dtos.request.auth;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SocialAccountDTO {
  private String provider;
  private String providerUserId;
  private LocalDateTime linkedAt;
}
