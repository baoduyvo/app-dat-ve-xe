package doan.cuoiky.nhom1.services.common.ratelimit;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 * Đếm số lần gọi theo cửa sổ trượt. Lưu trong bộ nhớ: khởi động lại thì đếm lại từ đầu, chạy nhiều
 * máy chủ thì phải chuyển sang Redis.
 */
@Service
@RequiredArgsConstructor
public class RateLimitService {

  private final Map<String, Calls> callsByKey = new ConcurrentHashMap<>();
  private final Clock clock;

  /**
   * Ghi nhận một lần gọi nếu còn lượt. Lần bị từ chối không được tính nên không kéo dài thời gian
   * chờ.
   *
   * @return 0 nếu được phép, ngược lại là số giây phải chờ
   */
  public long tryAcquire(String key, int capacity, Duration window) {
    if (capacity <= 0) {
      return window.toSeconds();
    }
    AtomicLong waitSeconds = new AtomicLong();
    callsByKey.compute(
        key,
        (k, existing) -> {
          Calls calls = existing != null ? existing : new Calls(window, new ArrayDeque<>());
          Instant now = clock.instant();
          calls.dropExpired(now);
          if (calls.times.size() < capacity) {
            calls.times.addLast(now);
          } else {
            Duration wait = Duration.between(now, calls.times.getFirst().plus(window));
            waitSeconds.set(Math.max(1, wait.plusMillis(999).toSeconds()));
          }
          return calls;
        });
    return waitSeconds.get();
  }

  @Scheduled(fixedDelay = 600_000)
  public void removeExpired() {
    Instant now = clock.instant();
    callsByKey
        .keySet()
        .forEach(
            key ->
                callsByKey.computeIfPresent(
                    key,
                    (k, calls) -> {
                      calls.dropExpired(now);
                      return calls.times.isEmpty() ? null : calls;
                    }));
  }

  int size() {
    return callsByKey.size();
  }

  private record Calls(Duration window, Deque<Instant> times) {
    void dropExpired(Instant now) {
      while (!times.isEmpty() && !times.getFirst().plus(window).isAfter(now)) {
        times.removeFirst();
      }
    }
  }
}
