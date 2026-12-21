package doan.cuoiky.nhom1.configs.filter;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.configs.properties.InternalApiProperties;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.services.common.jwt.JwtService;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

class AuthenticationFilterTest extends MockitoTestBase {
  @Mock JwtService jwtService;
  @Mock UserRepository userRepository;
  @Mock FilterChain chain;
  private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/trips");
  private final MockHttpServletResponse response = new MockHttpServletResponse();
  private final User user = user(1, "a@test.vn");
  private AuthenticationFilter filter;

  @BeforeEach
  void setUp() {
    InternalApiProperties internal = new InternalApiProperties();
    internal.setKey("khoa-noi-bo");
    internal.setAuthorities(new String[] {"ROLE_INTERNAL"});
    filter = new AuthenticationFilter(jwtService, userRepository, internal);
  }

  @Test
  void requestWithoutTokenStaysAnonymous() throws Exception {
    request.addHeader("Authorization", "Basic abc");
    filter.doFilter(request, response, chain);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    verify(chain).doFilter(request, response);
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void acceptsTokenFromHeaderOrParameter(boolean fromHeader) throws Exception {
    if (fromHeader) {
      request.addHeader("Authorization", "Bearer jwt");
    } else {
      request.setParameter("access_token", "jwt");
    }
    tokenBelongsTo("a@test.vn");
    when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
    Authentication authentication = new UsernamePasswordAuthenticationToken("a@test.vn", "jwt");
    when(jwtService.getAuthentication("jwt")).thenReturn(authentication);
    filter.doFilter(request, response, chain);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isSameAs(authentication);
    verify(chain).doFilter(request, response);
  }

  @Test
  void unknownOrLockedUserIsRejected() throws Exception {
    request.addHeader("Authorization", "Bearer jwt");
    tokenBelongsTo("a@test.vn");
    assertBusinessError(
        UserErrorCode.USER_NOT_FOUND.get(), () -> filter.doFilter(request, response, chain));
    user.setIsActive(false);
    when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
    assertBusinessError(
        AuthErrorCode.AUTH_INACTIVE_USER.get(), () -> filter.doFilter(request, response, chain));
    verifyNoInteractions(chain);
  }

  @Test
  void internalApiKey() throws Exception {
    request.addHeader("X-Internal-Api-Key", "khoa-noi-bo");
    filter.doFilter(request, response, chain);
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    assertThat(authentication.getName()).isEqualTo("internal-service");
    assertThat(authentication.getAuthorities())
        .extracting("authority")
        .containsExactly("ROLE_INTERNAL");
    verifyNoInteractions(jwtService);
  }

  @Test
  void wrongInternalApiKeyIsIgnored() throws Exception {
    request.addHeader("X-Internal-Api-Key", "sai");
    filter.doFilter(request, response, chain);
    assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
  }

  @ParameterizedTest
  @CsvSource({
    "POST,/api/v1/auth/login,true",
    "GET,/swagger-ui/index.html,true",
    "GET,/api/v1/auth/login,false",
    "GET,/api/v1/trips,false"
  })
  void publicApisSkipTheFilter(String method, String path, boolean skipped) throws Exception {
    assertThat(filter.shouldNotFilter(new MockHttpServletRequest(method, path))).isEqualTo(skipped);
  }

  private void tokenBelongsTo(String email) {
    Claims claims = mock(Claims.class);
    when(claims.getSubject()).thenReturn(email);
    when(jwtService.validateToken("jwt")).thenReturn(claims);
  }
}
