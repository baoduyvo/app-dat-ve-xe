package doan.cuoiky.nhom1.services.auth;

import doan.cuoiky.nhom1.dao.entities.group1.Token;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.TokenRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.request.auth.ResetPasswordRequestDTO;
import doan.cuoiky.nhom1.services.common.email.EmailService;
import doan.cuoiky.nhom1.services.common.otp.OTPService;
import doan.cuoiky.nhom1.shared.enums.auth.TokenMetadata;
import doan.cuoiky.nhom1.shared.enums.auth.TokenType;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ForgotPasswordService {

  private final UserRepository userRepository;
  private final TokenRepository tokenRepository;
  private final PasswordEncoder passwordEncoder;
  private final EmailService emailService;
  private final OTPService otpService;

  private static final int CODE_EXPIRY_MINUTES = 15;
  private static final int RESET_TOKEN_EXPIRY_MINUTES = 30;

  @Transactional
  public void sendResetCodeToEmail(String email) {

    User user =
        userRepository
            .findByEmail(email)
            .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND.get()));

    if (user.isDeleted()) {
      throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
    }

    tokenRepository.revokeAllByUserUuidAndType(user.getUuid(), TokenType.PASSWORD_RESET_OTP);

    String otpResetPassword = otpService.generateOTP();
    Token token =
        Token.builder()
            .tokenValue(otpResetPassword)
            .type(TokenType.PASSWORD_RESET_OTP)
            .expiresAt(Instant.now().plusMillis(TimeUnit.MINUTES.toMillis(CODE_EXPIRY_MINUTES)))
            .isRevoked(false)
            .user(user)
            .build();

    tokenRepository.save(token);

    emailService.sendPasswordResetEmail(email, user.getFullName(), otpResetPassword);
  }

  @Transactional
  public String verifyResetCode(String code) {

    Token token = getTokenByValueAndType(code, TokenType.PASSWORD_RESET_OTP);

    if (token.isRevoked()) {
      throw new BusinessException(AuthErrorCode.AUTH_EXPIRED_REVOKED_TOKEN.get());
    }

    if (token.getExpiresAt().isBefore(Instant.now())) {
      tokenRepository.revokeByTokenValue(code);
      throw new BusinessException(AuthErrorCode.AUTH_EXPIRED_TOKEN.get());
    }

    User user = token.getUser();

    tokenRepository.revokeByTokenValue(code);
    tokenRepository.revokeAllByUserUuidAndType(user.getUuid(), TokenType.PASSWORD_RESET_TOKEN);

    String resetToken = UUID.randomUUID().toString();
    Token resetTokenEntity =
        Token.builder()
            .tokenValue(resetToken)
            .type(TokenType.PASSWORD_RESET_TOKEN)
            .expiresAt(
                Instant.now().plusMillis(TimeUnit.MINUTES.toMillis(RESET_TOKEN_EXPIRY_MINUTES)))
            .isRevoked(false)
            .user(user)
            .metadata(TokenMetadata.VERIFIED.name())
            .build();
    tokenRepository.save(resetTokenEntity);

    return resetToken;
  }

  @Transactional
  public void resetPassword(ResetPasswordRequestDTO request) {

    if (!Objects.equals(request.getNewPassword(), request.getConfirmNewPassword())) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_PASSWORD_CONFIRM.get());
    }

    Token token = getTokenByValueAndType(request.getResetToken(), TokenType.PASSWORD_RESET_TOKEN);

    if (token.isRevoked()) {
      throw new BusinessException(AuthErrorCode.AUTH_EXPIRED_REVOKED_TOKEN.get());
    }

    if (token.getExpiresAt().isBefore(Instant.now())) {
      tokenRepository.revokeByTokenValue(request.getResetToken());
      throw new BusinessException(AuthErrorCode.AUTH_EXPIRED_TOKEN.get());
    }

    if (!TokenMetadata.VERIFIED.name().equals(token.getMetadata())) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_RESET_TOKEN.get());
    }

    User user = token.getUser();

    if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_PASSWORD_SAME.get());
    }

    user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
    userRepository.save(user);

    tokenRepository.revokeByTokenValue(request.getResetToken());
    tokenRepository.revokeAllActiveRefreshTokensByUserUuid(user.getUuid());
  }

  private Token getTokenByValueAndType(String value, TokenType type) {
    return tokenRepository
        .findByTokenValueAndType(value, type)
        .orElseThrow(() -> new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get()));
  }
}
