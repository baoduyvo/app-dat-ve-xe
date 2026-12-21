package doan.cuoiky.nhom1.services.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class OAuthStateServiceTest {
  private final OAuthStateService service = new OAuthStateService();

  @Test
  void stateCanBeUsedOnlyOnce() {
    String state = service.generateState();
    assertThat(service.verifyAndConsume(state)).isTrue();
    assertThat(service.verifyAndConsume(state)).isFalse();
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {" ", "la"})
  void unknownStateIsRejected(String state) {
    assertThat(service.verifyAndConsume(state)).isFalse();
  }

  @Test
  void expiredStateIsRejectedAndCleanedUp() {
    store().put("cu", 0L);
    assertThat(service.verifyAndConsume("cu")).isFalse();

    store().put("cu", 0L);
    String fresh = service.generateState();
    service.cleanupExpiredStates();
    service.cleanupExpiredStates();
    assertThat(store()).containsOnlyKeys(fresh);
  }

  @SuppressWarnings("unchecked")
  private Map<String, Long> store() {
    return (Map<String, Long>) ReflectionTestUtils.getField(service, "stateStore");
  }
}
