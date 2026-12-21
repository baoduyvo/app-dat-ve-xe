package doan.cuoiky.nhom1.services.auth;

import doan.cuoiky.nhom1.configs.properties.CaptchaProperties;
import doan.cuoiky.nhom1.services.common.captcha.CaptchaService;
import doan.cuoiky.nhom1.services.common.ratelimit.ClientIpResolver;
import doan.cuoiky.nhom1.services.common.ratelimit.RateLimitService;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.shared.exception.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Duration;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Chống đăng ký hàng loạt: mỗi IP và cả hệ thống có một số lượt không cần CAPTCHA, hết lượt thì
 * phải vượt qua CAPTCHA. Dù có CAPTCHA, mỗi IP vẫn chỉ đăng ký được 5 lần trong một giờ.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RegistrationGuard {

  private static final int MAX_PER_IP = 5;
  private static final Duration IP_WINDOW = Duration.ofHours(1);
  private static final Duration TOTAL_WINDOW = Duration.ofMinutes(10);

  private final CaptchaProperties captchaProperties;
  private final CaptchaService captchaService;
  private final RateLimitService rateLimitService;
  private final ClientIpResolver clientIpResolver;

  public void check(HttpServletRequest request, String captchaToken) {
    Optional<String> ip = clientIpResolver.resolve(request);
    if (ip.isEmpty()) {
      // Dùng IP của proxy thì mọi khách chung một lượt đếm, cả hệ thống sẽ bị chặn
      log.warn(
          "Rate limit skipped for register: no client IP, check app.rate-limit.client-ip-header");
    }

    boolean needsCaptcha = isMassRegistration(ip);
    // Chưa có CAPTCHA thì báo ngay, không tính vào 5 lượt để khách còn lượt gửi lại
    if (needsCaptcha && !StringUtils.hasText(captchaToken)) {
      throw new BusinessException(AuthErrorCode.CAPTCHA_REQUIRED.get());
    }

    ip.ifPresent(this::useIpAttempt);
    if (needsCaptcha) {
      captchaService.verify(captchaToken);
    }
  }

  private boolean isMassRegistration(Optional<String> ip) {
    boolean ipHasFreeTurn =
        ip.isEmpty()
            || rateLimitService.tryAcquire(
                    "register-free|" + ip.get(), captchaProperties.getFreePerIp(), IP_WINDOW)
                == 0;
    if (ipHasFreeTurn
        && rateLimitService.tryAcquire(
                "register-free", captchaProperties.getFreeInTotal(), TOTAL_WINDOW)
            == 0) {
      return false;
    }

    if (ipHasFreeTurn) {
      log.warn(
          "Mass registration detected: more than {} in {} minutes, captcha enabled: {}",
          captchaProperties.getFreeInTotal(),
          TOTAL_WINDOW.toMinutes(),
          captchaService.isEnabled());
    }
    return captchaService.isEnabled();
  }

  private void useIpAttempt(String ip) {
    long waitSeconds = rateLimitService.tryAcquire("register|" + ip, MAX_PER_IP, IP_WINDOW);
    if (waitSeconds > 0) {
      log.warn("Rate limit exceeded for register from {}", ip);
      throw new RateLimitExceededException(waitSeconds);
    }
  }
}
