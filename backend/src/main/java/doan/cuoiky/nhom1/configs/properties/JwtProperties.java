package doan.cuoiky.nhom1.configs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
@Getter
@Setter
public class JwtProperties {

  private String base64Secret;
  private Long expirationMs;
  private Long refreshExpirationMs;
  private Integer accessTokenValidityInMinutes;
  private Integer refreshTokenValidityInDay;
}
