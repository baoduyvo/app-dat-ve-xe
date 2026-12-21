package doan.cuoiky.nhom1.shared.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

class SecurityProblemSupportTest {
  private final SecurityProblemSupport support = new SecurityProblemSupport();
  private final MockHttpServletRequest request = new MockHttpServletRequest();
  private final MockHttpServletResponse response = new MockHttpServletResponse();

  @Test
  void notLoggedInIs401() throws Exception {
    support.commence(request, response, new BadCredentialsException("chua dang nhap"));
    assertThat(response.getStatus()).isEqualTo(401);
    assertThat(response.getContentAsString()).contains("chua dang nhap");
  }

  @Test
  void missingPermissionIs403() throws Exception {
    support.handle(request, response, new AccessDeniedException("cam"));
    assertThat(response.getStatus()).isEqualTo(403);
    assertThat(response.getContentAsString()).contains("cam");
  }
}
