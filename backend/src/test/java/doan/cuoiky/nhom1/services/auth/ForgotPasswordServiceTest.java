package doan.cuoiky.nhom1.services.auth;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.Token;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.TokenRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.request.auth.ResetPasswordRequestDTO;
import doan.cuoiky.nhom1.services.common.email.EmailService;
import doan.cuoiky.nhom1.shared.enums.auth.TokenMetadata;
import doan.cuoiky.nhom1.shared.enums.auth.TokenType;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.time.Duration;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.crypto.password.PasswordEncoder;

class ForgotPasswordServiceTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock TokenRepository tokenRepository;
  @Mock PasswordEncoder passwordEncoder;
  @Mock EmailService emailService;
  @Mock EmailCodeService emailCodeService;
  @InjectMocks ForgotPasswordService service;

  private final User user = user(1, "a@test.vn");
  private final Token token =
      Token.builder()
          .user(user)
          .expiresAt(inHours(1))
          .metadata(TokenMetadata.VERIFIED.name())
          .build();

  @Test
  void sendsOtpByEmail() {
    when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
    when(emailCodeService.issue(user, TokenType.PASSWORD_RESET_OTP, Duration.ofMinutes(15)))
        .thenReturn("123456");
    service.sendResetCodeToEmail("a@test.vn");
    verify(emailService).sendPasswordResetEmail("a@test.vn", "User 1", "123456");
  }

  @Test
  void sendRejectsUnknownOrLockedUser() {
    assertBusinessError(
        UserErrorCode.USER_NOT_FOUND.get(), () -> service.sendResetCodeToEmail("a@test.vn"));
    user.setIsActive(false);
    when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
    assertBusinessError(
        AuthErrorCode.AUTH_INACTIVE_USER.get(), () -> service.sendResetCodeToEmail("a@test.vn"));
    verifyNoInteractions(emailService);
  }

  @Test
  void verifyCodeGivesResetToken() {
    when(emailCodeService.verify("a@test.vn", "123456", TokenType.PASSWORD_RESET_OTP))
        .thenReturn(user);
    String resetToken = service.verifyResetCode("a@test.vn", "123456");
    Token saved = savedToken();
    assertThat(saved.getTokenValue()).isEqualTo(resetToken);
    assertThat(saved.getType()).isEqualTo(TokenType.PASSWORD_RESET_TOKEN);
    assertThat(saved.getMetadata()).isEqualTo("VERIFIED");
  }

  @Test
  void wrongCodeGivesNoResetToken() {
    when(emailCodeService.verify("a@test.vn", "123456", TokenType.PASSWORD_RESET_OTP))
        .thenThrow(new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get()));
    assertBusinessError(
        AuthErrorCode.AUTH_INVALID_TOKEN.get(),
        () -> service.verifyResetCode("a@test.vn", "123456"));
    verify(tokenRepository, never()).save(any());
  }

  @Test
  void resetChangesPasswordAndLogsOutEverywhere() {
    tokenIs("reset", TokenType.PASSWORD_RESET_TOKEN);
    when(passwordEncoder.encode("matkhaumoi")).thenReturn("hash-moi");
    service.resetPassword(request("matkhaumoi", "matkhaumoi"));
    assertThat(user.getPasswordHash()).isEqualTo("hash-moi");
    verify(tokenRepository).revokeByTokenValue("reset");
    verify(tokenRepository).revokeAllActiveRefreshTokensByUserUuid(user.getUuid());
  }

  @Test
  void resetRejectsBadInput() {
    assertResetRejected(AuthErrorCode.AUTH_INVALID_PASSWORD_CONFIRM, request("a", "b"));
    ResetPasswordRequestDTO request = request("matkhaumoi", "matkhaumoi");
    tokenIs("reset", TokenType.PASSWORD_RESET_TOKEN);
    when(passwordEncoder.matches("matkhaumoi", "hash-1")).thenReturn(true);
    assertResetRejected(AuthErrorCode.AUTH_INVALID_PASSWORD_SAME, request);
    user.setIsActive(false);
    assertResetRejected(AuthErrorCode.AUTH_INACTIVE_USER, request);
    token.setMetadata(null);
    assertResetRejected(AuthErrorCode.AUTH_INVALID_RESET_TOKEN, request);
    token.setExpiresAt(inHours(-1));
    assertResetRejected(AuthErrorCode.AUTH_EXPIRED_TOKEN, request);
    token.setRevoked(true);
    assertResetRejected(AuthErrorCode.AUTH_EXPIRED_REVOKED_TOKEN, request);
    verify(userRepository, never()).save(any());
  }

  private void assertResetRejected(AuthErrorCode expected, ResetPasswordRequestDTO request) {
    assertBusinessError(expected.get(), () -> service.resetPassword(request));
  }

  private void tokenIs(String value, TokenType type) {
    when(tokenRepository.findByTokenValueAndType(value, type)).thenReturn(Optional.of(token));
  }

  private Token savedToken() {
    ArgumentCaptor<Token> saved = ArgumentCaptor.forClass(Token.class);
    verify(tokenRepository).save(saved.capture());
    return saved.getValue();
  }

  private static ResetPasswordRequestDTO request(String password, String confirm) {
    return ResetPasswordRequestDTO.builder()
        .resetToken("reset")
        .newPassword(password)
        .confirmNewPassword(confirm)
        .build();
  }
}
