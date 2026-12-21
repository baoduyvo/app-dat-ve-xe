package doan.cuoiky.nhom1.services.common.ratelimit;

import doan.cuoiky.nhom1.shared.annotation.RateLimit;
import doan.cuoiky.nhom1.shared.exception.RateLimitExceededException;
import java.time.Duration;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/** Chạy sau khi dữ liệu đã qua kiểm tra (@Valid), nên khách gõ sai định dạng không bị mất lượt. */
@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class RateLimitAspect {

  private final RateLimitService rateLimitService;
  private final ClientIpResolver clientIpResolver;

  @Before("@annotation(rateLimit)")
  public void check(JoinPoint joinPoint, RateLimit rateLimit) {
    if (rateLimit.capacity() <= 0
        || !(RequestContextHolder.getRequestAttributes()
            instanceof ServletRequestAttributes attributes)) {
      return;
    }

    String api = joinPoint.getSignature().toShortString();
    Optional<String> ip = clientIpResolver.resolve(attributes.getRequest());
    if (ip.isEmpty()) {
      // Dùng IP của proxy thì mọi khách chung một lượt đếm, cả hệ thống sẽ bị chặn
      log.warn(
          "Rate limit skipped for {}: no client IP, check app.rate-limit.client-ip-header", api);
      return;
    }

    long waitSeconds =
        rateLimitService.tryAcquire(
            api + "|" + ip.get(),
            rateLimit.capacity(),
            Duration.ofSeconds(rateLimit.windowSeconds()));
    if (waitSeconds > 0) {
      log.warn("Rate limit exceeded for {} from {}", api, ip.get());
      throw new RateLimitExceededException(waitSeconds);
    }
  }
}
