package doan.cuoiky.nhom1.shared.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ClientIpUtilsTest {
  private final MockHttpServletRequest request = new MockHttpServletRequest();

  @Test
  void takesFirstAddressOfForwardedChain() {
    request.addHeader("X-Forwarded-For", " 203.0.113.5 , 10.0.0.1");
    assertThat(ClientIpUtils.getClientIp(request)).isEqualTo("203.0.113.5");
  }

  @Test
  void skipsEmptyAndUnknownHeaders() {
    request.addHeader("X-Forwarded-For", "unknown");
    request.addHeader("Proxy-Client-IP", "");
    request.addHeader("WL-Proxy-Client-IP", "198.51.100.7");
    assertThat(ClientIpUtils.getClientIp(request)).isEqualTo("198.51.100.7");
  }

  @Test
  void fallsBackToRemoteAddress() {
    request.setRemoteAddr("192.0.2.1");
    assertThat(ClientIpUtils.getClientIp(request)).isEqualTo("192.0.2.1");
  }
}
