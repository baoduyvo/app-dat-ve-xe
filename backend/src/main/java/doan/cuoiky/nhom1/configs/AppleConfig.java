package doan.cuoiky.nhom1.configs;

import doan.cuoiky.nhom1.configs.properties.AppleProperties;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.web.client.RestTemplate;

@Configuration
@RequiredArgsConstructor
public class AppleConfig {

  public static final String ISSUER = "https://appleid.apple.com";
  private static final int TIMEOUT_MS = 10_000;

  private final AppleProperties appleProperties;

  /** Kiểm tra chữ ký bằng khóa công khai của Apple, thời hạn, nơi phát hành và app nhận token. */
  @Bean
  public JwtDecoder appleJwtDecoder() {
    SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
    requestFactory.setConnectTimeout(TIMEOUT_MS);
    requestFactory.setReadTimeout(TIMEOUT_MS);

    NimbusJwtDecoder decoder =
        NimbusJwtDecoder.withJwkSetUri(appleProperties.getJwkSetUri())
            .restOperations(new RestTemplate(requestFactory))
            .build();
    decoder.setJwtValidator(
        new DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer(ISSUER),
            new JwtClaimValidator<List<String>>(
                JwtClaimNames.AUD,
                audience ->
                    audience != null
                        && audience.stream().anyMatch(appleProperties.getClientIds()::contains)),
            // Bộ kiểm tra mặc định bỏ qua token không có thời hạn
            new JwtClaimValidator<>(JwtClaimNames.EXP, expiresAt -> expiresAt != null)));
    return decoder;
  }
}
