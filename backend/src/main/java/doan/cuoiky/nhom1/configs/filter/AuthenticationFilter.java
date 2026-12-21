package doan.cuoiky.nhom1.configs.filter;

import doan.cuoiky.nhom1.configs.properties.InternalApiProperties;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.services.common.jwt.JwtService;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.shared.security.SecurityConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class AuthenticationFilter extends OncePerRequestFilter {

  private static final String AUTHORIZATION_HEADER = "Authorization";
  private static final String AUTHORIZATION_TOKEN = "access_token";
  private static final String INTERNAL_API_KEY_HEADER = "X-Internal-Api-Key";

  private final JwtService jwtService;
  private final UserRepository userRepository;
  private final InternalApiProperties internalApiProperties;

  @Override
  protected boolean shouldNotFilter(@NotNull HttpServletRequest request) throws ServletException {

    String path = request.getRequestURI();
    String method = request.getMethod();
    AntPathMatcher matcher = new AntPathMatcher();

    return SecurityConstants.PUBLIC_API_MAP.entrySet().stream()
        .anyMatch(
            entry ->
                entry.getKey().name().equalsIgnoreCase(method)
                    && entry.getValue().stream().anyMatch(pattern -> matcher.match(pattern, path)));
  }

  @Override
  protected void doFilterInternal(
      @NotNull HttpServletRequest request,
      @NotNull HttpServletResponse response,
      @NotNull FilterChain filterChain)
      throws ServletException, IOException {

    String internalApiKeyValue = request.getHeader(INTERNAL_API_KEY_HEADER);

    if (StringUtils.hasText(internalApiKeyValue)
        && internalApiKeyValue.equals(internalApiProperties.getKey())) {
      List<SimpleGrantedAuthority> authorities =
          Arrays.stream(internalApiProperties.getAuthorities())
              .map(SimpleGrantedAuthority::new)
              .collect(Collectors.toList());

      Authentication authentication =
          new UsernamePasswordAuthenticationToken("internal-service", null, authorities);
      SecurityContextHolder.getContext().setAuthentication(authentication);
      filterChain.doFilter(request, response);
      return;
    }

    // get token from request
    String jwt = getAccessToken(request);

    // validate token
    if (StringUtils.hasText(jwt)) {

      // get device info
      var claims = jwtService.validateToken(jwt);

      // get user
      String email = claims.getSubject();
      var user =
          userRepository
              .findByEmail(email)
              .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND.get()));

      if (!user.hasAccess()) {
        throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
      }

      Authentication authentication = jwtService.getAuthentication(jwt);
      SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    filterChain.doFilter(request, response);
  }

  private String getAccessToken(HttpServletRequest request) {

    String token = request.getHeader(AUTHORIZATION_HEADER);

    if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
      return token.substring(7);
    }

    String jwt = request.getParameter(AUTHORIZATION_TOKEN);

    if (StringUtils.hasText(jwt)) {
      return jwt;
    }

    return null;
  }
}
