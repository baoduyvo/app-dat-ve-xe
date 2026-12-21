package doan.cuoiky.nhom1.services.auth;

import doan.cuoiky.nhom1.dao.entities.group1.Token;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.TokenRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.services.common.otp.OTPService;
import doan.cuoiky.nhom1.services.common.ratelimit.RateLimitService;
import doan.cuoiky.nhom1.shared.enums.auth.TokenType;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.shared.exception.RateLimitExceededException;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Mã 6 số gửi qua email (xác thực email, quên mật khẩu), có giới hạn để không dò được mã. */
@Service
@RequiredArgsConstructor
public class EmailCodeService {

  static final int MAX_ATTEMPTS = 5;
  private static final int MAX_SENDS_PER_HOUR = 5;
  private static final Duration SEND_INTERVAL = Duration.ofSeconds(60);

  private final UserRepository userRepository;
  private final TokenRepository tokenRepository;
  private final OTPService otpService;
  private final RateLimitService rateLimitService;

  /**
   * Hủy mã cũ và tạo mã mới. Mỗi mã mới lại có thêm lượt nhập, nên phải giới hạn cả số lần tạo.
   *
   * @throws RateLimitExceededException nếu chưa đủ 60 giây hoặc đã quá 5 mã trong một giờ
   */
  @Transactional
  public String issue(User user, TokenType type, Duration validity) {
    String key = "email-code|" + type + "|" + user.getEmail();
    checkLimit(key + "|interval", 1, SEND_INTERVAL);
    checkLimit(key + "|hour", MAX_SENDS_PER_HOUR, Duration.ofHours(1));

    tokenRepository.revokeAllByUserUuidAndType(user.getUuid(), type);
    String code = otpService.generateOTP();
    tokenRepository.save(
        Token.builder()
            .tokenValue(code)
            .type(type)
            .expiresAt(Instant.now().plus(validity))
            .isRevoked(false)
            .user(user)
            .build());
    return code;
  }

  /**
   * Kiểm tra mã của đúng email này rồi hủy mã. Transaction bên ngoài cũng phải khai báo
   * noRollbackFor = BusinessException, nếu không số lần nhập sai sẽ bị hoàn lại.
   */
  @Transactional(noRollbackFor = BusinessException.class)
  public User verify(String email, String code, TokenType type) {
    User user = userRepository.findByEmail(email).orElseThrow(EmailCodeService::invalidCode);
    Token token =
        tokenRepository.findActiveByUserAndType(user.getId(), type).stream()
            .findFirst()
            .orElseThrow(EmailCodeService::invalidCode);

    // Trừ lượt trước khi so sánh, để gửi nhiều yêu cầu cùng lúc cũng không vượt được giới hạn
    if (tokenRepository.useAttempt(token.getId(), MAX_ATTEMPTS) == 0) {
      throw new BusinessException(AuthErrorCode.AUTH_EXPIRED_REVOKED_TOKEN.get());
    }
    if (!token.getTokenValue().equals(code)) {
      throw invalidCode();
    }
    if (token.getExpiresAt().isBefore(Instant.now())) {
      throw new BusinessException(AuthErrorCode.AUTH_EXPIRED_TOKEN.get());
    }
    if (!user.hasAccess()) {
      throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
    }

    tokenRepository.revokeAllByUserUuidAndType(user.getUuid(), type);
    return user;
  }

  private void checkLimit(String key, int capacity, Duration window) {
    long waitSeconds = rateLimitService.tryAcquire(key, capacity, window);
    if (waitSeconds > 0) {
      throw new RateLimitExceededException(waitSeconds);
    }
  }

  /** Cùng một lỗi cho email không tồn tại, không có mã và mã sai. */
  private static BusinessException invalidCode() {
    return new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get());
  }
}
