package doan.cuoiky.nhom1.services.auth;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.Token;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.TokenRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.services.common.otp.OTPService;
import doan.cuoiky.nhom1.services.common.ratelimit.RateLimitService;
import doan.cuoiky.nhom1.shared.enums.auth.TokenType;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.exception.RateLimitExceededException;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class EmailCodeServiceTest extends MockitoTestBase {
  private static final TokenType TYPE = TokenType.PASSWORD_RESET_OTP;

  @Mock UserRepository userRepository;
  @Mock TokenRepository tokenRepository;
  @Mock OTPService otpService;
  @Mock RateLimitService rateLimitService;
  @InjectMocks EmailCodeService service;

  private final User user = user(1, "a@test.vn");
  private final Token token =
      Token.builder().id(9L).tokenValue("123456").type(TYPE).user(user).build();

  @BeforeEach
  void setUp() {
    token.setExpiresAt(inHours(1));
    lenient().when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
    lenient()
        .when(tokenRepository.findActiveByUserAndType(user.getId(), TYPE))
        .thenReturn(List.of(token));
    lenient().when(tokenRepository.useAttempt(9L, 5)).thenReturn(1);
  }

  @Test
  void issueReplacesOldCode() {
    when(otpService.generateOTP()).thenReturn("654321");
    assertThat(service.issue(user, TYPE, Duration.ofMinutes(15))).isEqualTo("654321");
    verify(tokenRepository).revokeAllByUserUuidAndType(user.getUuid(), TYPE);
    ArgumentCaptor<Token> saved = ArgumentCaptor.forClass(Token.class);
    verify(tokenRepository).save(saved.capture());
    assertThat(saved.getValue().getTokenValue()).isEqualTo("654321");
    assertThat(saved.getValue().getAttempts()).isZero();
    assertThat(saved.getValue().getExpiresAt())
        .isBetween(Instant.now().plusSeconds(890), Instant.now().plusSeconds(901));
  }

  @ParameterizedTest
  @CsvSource({"interval,1,60", "hour,5,3600"})
  void issueIsLimitedPerEmail(String limit, int capacity, long seconds) {
    lenient()
        .when(
            rateLimitService.tryAcquire(
                contains("a@test.vn|" + limit), eq(capacity), eq(Duration.ofSeconds(seconds))))
        .thenReturn(30L);
    assertThatThrownBy(() -> service.issue(user, TYPE, Duration.ofMinutes(15)))
        .isInstanceOfSatisfying(
            RateLimitExceededException.class,
            e -> assertThat(e.getRetryAfterSeconds()).isEqualTo(30));
    verify(tokenRepository, never()).save(any());
    verify(tokenRepository, never()).revokeAllByUserUuidAndType(any(), any());
  }

  @Test
  void rightCodeIsUsedOnce() {
    assertThat(service.verify("a@test.vn", "123456", TYPE)).isSameAs(user);
    verify(tokenRepository).revokeAllByUserUuidAndType(user.getUuid(), TYPE);
  }

  @Test
  void unknownEmailMissingCodeAndWrongCodeLookTheSame() {
    assertRejected(AuthErrorCode.AUTH_INVALID_TOKEN, "khac@test.vn", "123456");
    assertRejected(AuthErrorCode.AUTH_INVALID_TOKEN, "a@test.vn", "000000");
    verify(tokenRepository, times(1)).useAttempt(9L, 5);
    when(tokenRepository.findActiveByUserAndType(user.getId(), TYPE)).thenReturn(List.of());
    assertRejected(AuthErrorCode.AUTH_INVALID_TOKEN, "a@test.vn", "123456");
  }

  @Test
  void rightCodeIsRejectedWhenAttemptsAreUsedUp() {
    when(tokenRepository.useAttempt(9L, 5)).thenReturn(0);
    assertRejected(AuthErrorCode.AUTH_EXPIRED_REVOKED_TOKEN, "a@test.vn", "123456");
  }

  @Test
  void rejectsExpiredCodeAndLockedUser() {
    user.setIsActive(false);
    assertRejected(AuthErrorCode.AUTH_INACTIVE_USER, "a@test.vn", "123456");
    token.setExpiresAt(inHours(-1));
    assertRejected(AuthErrorCode.AUTH_EXPIRED_TOKEN, "a@test.vn", "123456");
  }

  private void assertRejected(AuthErrorCode expected, String email, String code) {
    assertBusinessError(expected.get(), () -> service.verify(email, code, TYPE));
    verify(tokenRepository, never()).revokeAllByUserUuidAndType(any(), any());
  }
}
