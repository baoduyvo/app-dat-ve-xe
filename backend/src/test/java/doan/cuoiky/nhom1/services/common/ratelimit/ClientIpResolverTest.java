package doan.cuoiky.nhom1.services.common.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.configs.properties.RateLimitProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.mock.web.MockHttpServletRequest;

class ClientIpResolverTest {
  private final RateLimitProperties properties = new RateLimitProperties();
  private final ClientIpResolver resolver = new ClientIpResolver(properties);
  private final MockHttpServletRequest request = new MockHttpServletRequest();

  @Test
  void ignoresHeadersSentByTheClient() {
    request.setRemoteAddr("10.0.0.1");
    request.addHeader("X-Forwarded-For", "1.2.3.4");
    request.addHeader("CF-Connecting-IP", "1.2.3.4");
    assertThat(resolver.resolve(request)).contains("10.0.0.1");
  }

  @ParameterizedTest
  @CsvSource({
    "203.0.113.7, 203.0.113.7",
    "' 203.0.113.7 ', 203.0.113.7",
    "::ffff:203.0.113.7, 203.0.113.7",
    "2001:db8:1:2:3:4:5:6, 2001:db8:1:2:0:0:0:0/64",
    "2001:db8:1:2:ffff::1, 2001:db8:1:2:0:0:0:0/64",
    "fe80::1%en0, fe80:0:0:0:0:0:0:0/64"
  })
  void readsConfiguredHeader(String value, String expected) {
    properties.setClientIpHeader("CF-Connecting-IP");
    request.addHeader("CF-Connecting-IP", value);
    assertThat(resolver.resolve(request)).contains(expected);
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "unknown", "example.com", "999.1.1.1", "1.2.3", "1.2.3.4.", "a:b"})
  void rejectsInvalidIp(String value) {
    properties.setClientIpHeader("CF-Connecting-IP");
    request.addHeader("CF-Connecting-IP", value);
    assertThat(resolver.resolve(request)).isEmpty();
  }

  @Test
  void missingHeaderDoesNotFallBackToTheProxy() {
    properties.setClientIpHeader("CF-Connecting-IP");
    assertThat(resolver.resolve(request)).isEmpty();
  }
}
