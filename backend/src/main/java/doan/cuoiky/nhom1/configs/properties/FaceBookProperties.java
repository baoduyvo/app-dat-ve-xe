package doan.cuoiky.nhom1.configs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "spring.security.oauth2.client.registration.facebook")
@Getter
@Setter
public class FaceBookProperties {
  private String clientId;
  private String clientSecret;
  private String scope;
  private String redirectUri;
}
