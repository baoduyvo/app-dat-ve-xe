package doan.cuoiky.nhom1.services.auth;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class OAuthStateService {

  private final Map<String, Long> stateStore = new ConcurrentHashMap<>();
  private static final long STATE_EXPIRY_MS = TimeUnit.MINUTES.toMillis(5);

  public String generateState() {
    String state = UUID.randomUUID().toString();
    stateStore.put(state, System.currentTimeMillis());
    log.debug("Generated OAuth state: {}", state);
    return state;
  }

  public boolean verifyAndConsume(String state) {
    if (state == null || state.isBlank()) {
      log.warn("OAuth state is null or empty");
      return false;
    }

    Long timestamp = stateStore.remove(state);

    if (timestamp == null) {
      log.warn("OAuth state not found or already used: {}", state);
      return false;
    }

    long age = System.currentTimeMillis() - timestamp;
    if (age > STATE_EXPIRY_MS) {
      log.warn("OAuth state expired: {} (age: {}ms)", state, age);
      return false;
    }

    log.debug("OAuth state verified: {}", state);
    return true;
  }

  @Scheduled(fixedRate = 300000) // Every 5 minutes
  public void cleanupExpiredStates() {
    long now = System.currentTimeMillis();
    int removed = 0;

    var iterator = stateStore.entrySet().iterator();
    while (iterator.hasNext()) {
      var entry = iterator.next();
      if ((now - entry.getValue()) > STATE_EXPIRY_MS) {
        iterator.remove();
        removed++;
      }
    }

    if (removed > 0) {
      log.info("Cleaned up {} expired OAuth states", removed);
    }
  }
}
