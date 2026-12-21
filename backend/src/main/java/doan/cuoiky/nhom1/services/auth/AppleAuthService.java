package doan.cuoiky.nhom1.services.auth;

import doan.cuoiky.nhom1.configs.properties.AppleProperties;
import doan.cuoiky.nhom1.dtos.reponse.user.SocialUserResponseDTO;
import doan.cuoiky.nhom1.shared.enums.auth.SocialProvider;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@Slf4j
@RequiredArgsConstructor
public class AppleAuthService {

  private final AppleProperties appleProperties;
  private final JwtDecoder appleJwtDecoder;

  /**
   * Kiểm tra identity token do app iOS nhận từ Apple.
   *
   * @param nonce chuỗi gốc app đã tạo; Apple trả lại chuỗi này hoặc mã SHA-256 của nó trong token
   * @return thông tin khách; email là null nếu Apple không gửi hoặc chưa xác thực email
   */
  public SocialUserResponseDTO verifyToken(String identityToken, String nonce) {
    if (appleProperties.getClientIds().isEmpty()) {
      log.error("Apple login is not configured, set APPLE_CLIENT_ID");
      throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get());
    }

    Jwt jwt = decode(identityToken);
    if (!StringUtils.hasText(jwt.getSubject()) || !nonceMatches(jwt, nonce)) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get());
    }

    return SocialUserResponseDTO.builder()
        .provider(SocialProvider.APPLE.name())
        .providerUserId(jwt.getSubject())
        .email(isEmailVerified(jwt) ? jwt.getClaimAsString("email") : null)
        .build();
  }

  private Jwt decode(String identityToken) {
    try {
      return appleJwtDecoder.decode(identityToken);
    } catch (BadJwtException e) {
      log.warn("Apple identity token rejected: {}", e.getMessage());
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get());
    } catch (JwtException e) {
      log.error("Failed to load Apple public keys", e);
      throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get());
    }
  }

  /** Chỉ bỏ qua khi cả token lẫn app đều không dùng nonce. */
  private static boolean nonceMatches(Jwt jwt, String nonce) {
    String expected = jwt.getClaimAsString("nonce");
    if (expected == null) {
      return !StringUtils.hasText(nonce);
    }
    return nonce != null && (expected.equals(nonce) || expected.equals(sha256(nonce)));
  }

  /** Apple gửi email_verified dạng boolean hoặc chuỗi "true". */
  private static boolean isEmailVerified(Jwt jwt) {
    return "true".equalsIgnoreCase(jwt.getClaimAsString("email_verified"));
  }

  private static String sha256(String value) {
    try {
      byte[] hash =
          MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(hash);
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
