package doan.cuoiky.nhom1.shared.util;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.shared.security.SecurityConstants;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;

class SecurityUtilsTest {

  @AfterEach
  void clear() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void nothingWhenNotLoggedIn() {
    assertThat(SecurityUtils.getCurrentUserLogin()).isEmpty();
    assertThat(SecurityUtils.getCurrentUserJWT()).isEmpty();
    assertThat(SecurityUtils.isAuthenticated()).isFalse();
    assertThat(SecurityUtils.hasCurrentUserAnyOfAuthorities("ROLE_ADMIN")).isFalse();
  }

  @Test
  void readsLoginFromStringPrincipal() {
    login("a@test.vn", "jwt", "ROLE_ADMIN");
    assertThat(SecurityUtils.getCurrentUserLogin()).contains("a@test.vn");
    assertThat(SecurityUtils.getCurrentUserJWT()).contains("jwt");
    assertThat(SecurityUtils.isAuthenticated()).isTrue();
  }

  @Test
  void readsLoginFromUserDetails() {
    login(
        new org.springframework.security.core.userdetails.User("b@test.vn", "", List.of()),
        null,
        "ROLE_CLIENT");
    assertThat(SecurityUtils.getCurrentUserLogin()).contains("b@test.vn");
    assertThat(SecurityUtils.getCurrentUserJWT()).isEmpty();
  }

  @Test
  void unknownPrincipalTypeGivesNoLogin() {
    login(42, null);
    assertThat(SecurityUtils.getCurrentUserLogin()).isEmpty();
  }

  @Test
  void anonymousIsNotAuthenticated() {
    login("anonymousUser", null, SecurityConstants.ANONYMOUS);
    assertThat(SecurityUtils.isAuthenticated()).isFalse();
  }

  @Test
  void checksAuthorities() {
    login("a@test.vn", null, "ROLE_ADMIN");
    assertThat(SecurityUtils.hasCurrentUserAnyOfAuthorities("ROLE_X", "ROLE_ADMIN")).isTrue();
    assertThat(SecurityUtils.hasCurrentUserNoneOfAuthorities("ROLE_ADMIN")).isFalse();
    assertThat(SecurityUtils.hasCurrentUserNoneOfAuthorities("ROLE_X")).isTrue();
  }

  @Test
  void writesErrorAsJson() throws Exception {
    MockHttpServletResponse response = new MockHttpServletResponse();
    SecurityUtils.responseFailCredential(response, HttpStatus.FORBIDDEN, "khong co quyen");
    assertThat(response.getStatus()).isEqualTo(403);
    assertThat(response.getContentType()).startsWith("application/json");
    assertThat(response.getContentAsString()).contains("403", "khong co quyen");
  }

  private static void login(Object principal, Object credentials, String... authorities) {
    SecurityContextHolder.getContext()
        .setAuthentication(
            new UsernamePasswordAuthenticationToken(
                principal, credentials, AuthorityUtils.createAuthorityList(authorities)));
  }
}
