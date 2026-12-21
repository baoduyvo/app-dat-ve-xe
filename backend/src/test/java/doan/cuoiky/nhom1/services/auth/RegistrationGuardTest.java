package doan.cuoiky.nhom1.services.auth;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import doan.cuoiky.nhom1.configs.properties.CaptchaProperties;
import doan.cuoiky.nhom1.configs.properties.RateLimitProperties;
import doan.cuoiky.nhom1.services.common.captcha.CaptchaService;
import doan.cuoiky.nhom1.services.common.ratelimit.ClientIpResolver;
import doan.cuoiky.nhom1.services.common.ratelimit.RateLimitService;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.shared.exception.RateLimitExceededException;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.mock.web.MockHttpServletRequest;

class RegistrationGuardTest extends MockitoTestBase {
  @Mock CaptchaService captchaService;
  private final CaptchaProperties captcha = new CaptchaProperties();
  private final RateLimitProperties rateLimit = new RateLimitProperties();
  private RegistrationGuard guard;

  @BeforeEach
  void setUp() {
    lenient().when(captchaService.isEnabled()).thenReturn(true);
    guard =
        new RegistrationGuard(
            captcha,
            captchaService,
            new RateLimitService(Clock.systemUTC()),
            new ClientIpResolver(rateLimit));
  }

  @Test
  void thirdRegistrationFromOneIpNeedsCaptcha() {
    register("10.0.0.1", null);
    register("10.0.0.1", null);
    assertCaptchaRequired("10.0.0.1");
    register("10.0.0.1", "tok");
    verify(captchaService).verify("tok");
    // IP khác không bị ảnh hưởng
    register("10.0.0.2", null);
  }

  @Test
  void askingForCaptchaDoesNotUseAnAttemptButTheLimitStillApplies() {
    register("10.0.0.1", null);
    register("10.0.0.1", null);
    for (int i = 0; i < 10; i++) {
      assertCaptchaRequired("10.0.0.1");
    }
    for (int i = 0; i < 3; i++) {
      register("10.0.0.1", "tok");
    }
    assertThatThrownBy(() -> register("10.0.0.1", "tok"))
        .isInstanceOf(RateLimitExceededException.class);
    // Hết lượt thì không gọi nhà cung cấp nữa
    verify(captchaService, times(3)).verify("tok");
  }

  @Test
  void manyIpsTogetherNeedCaptcha() {
    for (int i = 0; i < captcha.getFreeInTotal(); i++) {
      register("10.0.1." + i, null);
    }
    assertCaptchaRequired("10.0.2.1");
    register("10.0.2.1", "tok");
  }

  @Test
  void wrongCaptchaIsRejected() {
    captcha.setFreePerIp(0);
    doThrow(new BusinessException(AuthErrorCode.CAPTCHA_INVALID.get()))
        .when(captchaService)
        .verify("sai");
    assertBusinessError(AuthErrorCode.CAPTCHA_INVALID.get(), () -> register("10.0.0.1", "sai"));
  }

  @Test
  void withoutSecretKeyOnlyTheIpLimitApplies() {
    lenient().when(captchaService.isEnabled()).thenReturn(false);
    for (int i = 0; i < 5; i++) {
      register("10.0.0.1", null);
    }
    assertThatThrownBy(() -> register("10.0.0.1", null))
        .isInstanceOf(RateLimitExceededException.class);
    verify(captchaService, never()).verify(any());
  }

  @Test
  void unknownIpIsOnlyLimitedInTotal() {
    rateLimit.setClientIpHeader("CF-Connecting-IP");
    captcha.setFreeInTotal(6);
    for (int i = 0; i < 6; i++) {
      assertThatCode(() -> register("10.0.0.1", null)).doesNotThrowAnyException();
    }
    assertCaptchaRequired("10.0.0.1");
  }

  private void assertCaptchaRequired(String ip) {
    assertBusinessError(AuthErrorCode.CAPTCHA_REQUIRED.get(), () -> register(ip, null));
  }

  private void register(String ip, String captchaToken) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setRemoteAddr(ip);
    guard.check(request, captchaToken);
  }
}
