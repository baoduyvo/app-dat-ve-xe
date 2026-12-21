package doan.cuoiky.nhom1.shared.security;

import java.util.List;
import java.util.Map;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpMethod;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SecurityConstants {

  public static final String ANONYMOUS = "ROLE_ANONYMOUS";

  public static final Map<HttpMethod, List<String>> PUBLIC_API_MAP =
      Map.of(
          HttpMethod.GET,
          List.of(
              "/swagger-ui/**",
              "/v3/api-docs",
              "/v3/api-docs/**",
              "/api-docs/**",
              "/api/v1/auth/verify-email-page",
              "/api/v1/auth/google/*/redirect",
              "/api/v1/auth/callback/google",
              "/api/v1/payment/vn-pay/callback",
              "/api/v1/payment/paypal/callback"),
          HttpMethod.POST,
          List.of(
              "/api/v1/auth/login",
              "/api/v1/auth/social/login",
              "/api/v1/auth/register",
              "/api/v1/auth/check-info",
              "/api/v1/auth/resend-email-verification",
              "/api/v1/auth/verify-email",
              "/api/v1/auth/send-otp",
              "/api/v1/auth/verify-otp",
              "/api/v1/auth/refresh-token",
              "/api/v1/auth/forgot-password",
              "/api/v1/auth/reset-password/verify",
              "/api/v1/auth/reset-password"),
          HttpMethod.PUT,
          List.of(),
          HttpMethod.PATCH,
          List.of(),
          HttpMethod.DELETE,
          List.of());

  public static final Map<HttpMethod, List<String>> PARTIAL_AUTH_API_MAP =
      Map.of(
          HttpMethod.GET,
          List.of(),
          HttpMethod.POST,
          List.of(),
          HttpMethod.PUT,
          List.of(),
          HttpMethod.PATCH,
          List.of(),
          HttpMethod.DELETE,
          List.of());
}
