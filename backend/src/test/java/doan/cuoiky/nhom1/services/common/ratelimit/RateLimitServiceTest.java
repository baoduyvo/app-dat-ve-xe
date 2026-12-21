package doan.cuoiky.nhom1.services.common.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.lenient;

import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

class RateLimitServiceTest extends MockitoTestBase {
  private static final Duration HOUR = Duration.ofHours(1);
  @Mock Clock clock;
  private Instant now = Instant.parse("2026-12-21T00:00:00Z");
  private RateLimitService service;

  @BeforeEach
  void setUp() {
    lenient().when(clock.instant()).thenAnswer(i -> now);
    service = new RateLimitService(clock);
  }

  @Test
  void sixthCallWaitsUntilTheFirstOneExpires() {
    for (int i = 0; i < 5; i++) {
      assertThat(call("a")).isZero();
      now = now.plus(Duration.ofMinutes(10));
    }
    assertThat(call("a")).isEqualTo(600);
    assertThat(call("b")).isZero();

    now = now.plus(Duration.ofMinutes(10));
    assertThat(call("a")).isZero();
    // Cửa sổ trượt: lượt thứ hai hết hạn sau 10 phút nữa, không mở lại cả 5 lượt
    assertThat(call("a")).isEqualTo(600);
  }

  @Test
  void zeroCapacityAllowsNothing() {
    assertThat(service.tryAcquire("a", 0, HOUR)).isEqualTo(3600);
    assertThat(service.size()).isZero();
  }

  @Test
  void waitIsRoundedUp() {
    IntStream.range(0, 5).forEach(i -> call("a"));
    now = now.plus(HOUR).minusMillis(1);
    assertThat(call("a")).isEqualTo(1);
  }

  @Test
  void parallelCallsCannotExceedTheLimit() {
    service = new RateLimitService(Clock.fixed(now, ZoneOffset.UTC));
    assertThat(IntStream.range(0, 1000).parallel().filter(i -> call("a") == 0).count())
        .isEqualTo(5);
  }

  @Test
  void removesOnlyExpiredKeys() {
    call("cu");
    now = now.plus(Duration.ofMinutes(30));
    call("moi");
    now = now.plus(Duration.ofMinutes(30));
    service.removeExpired();
    assertThat(service.size()).isEqualTo(1);
  }

  private long call(String key) {
    return service.tryAcquire(key, 5, HOUR);
  }
}
