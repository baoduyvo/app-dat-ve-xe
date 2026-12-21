package doan.cuoiky.nhom1.configs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "spring.security.oauth2.client.provider.facebook")
@Getter
@Setter
public class FaceBookProviderProperties {
  private String authorizationUri;
  private String tokenUri;
  private String userInfoUri;
  private String userNameAttribute;
}
