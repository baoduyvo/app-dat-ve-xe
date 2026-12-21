package doan.cuoiky.nhom1.services.common.jwt;

import doan.cuoiky.nhom1.configs.properties.JwtProperties;
import doan.cuoiky.nhom1.dao.entities.group1.Permission;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.*;
import java.util.stream.Collectors;
import javax.crypto.SecretKey;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;

@Service
public class JwtServiceImpl implements JwtService {

  private final RoleRepository roleRepository;

  private static final String AUTHORITIES_KEY = "auth";

  private final JwtParser jwtParser;
  private final SecretKey key;

  public JwtServiceImpl(JwtProperties jwtProperties, RoleRepository roleRepository) {

    this.roleRepository = roleRepository;

    // set secret key
    byte[] keyBytes;
    var secret = jwtProperties.getBase64Secret();
    keyBytes = Decoders.BASE64.decode(secret);
    key = Keys.hmacShaKeyFor(keyBytes);
    jwtParser = Jwts.parser().verifyWith(key).build();
  }

  @Override
  public String generateToken(Authentication authentication, long durationMs) {
    String authorities =
        authentication.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .collect(Collectors.joining(","));

    Date now = new Date();
    Date expiryDate = new Date(now.getTime() + durationMs);

    return Jwts.builder()
        .subject(authentication.getName())
        .claim(AUTHORITIES_KEY, authorities)
        .signWith(key)
        .expiration(expiryDate)
        .compact();
  }

  @Override
  public Authentication getAuthentication(String token) {
    Claims claims = jwtParser.parseSignedClaims(token).getPayload();

    var roles =
        Arrays.stream(claims.get(AUTHORITIES_KEY).toString().split(","))
            .filter(r -> !r.isBlank())
            .toList();

    List<String> permissions =
        roles.stream()
            .map(roleRepository::findByRoleName)
            .map(
                optRole ->
                    optRole.orElseThrow(
                        () -> new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get())))
            .flatMap(role -> role.getPermissions().stream())
            .map(Permission::getCode)
            .distinct()
            .toList();

    Collection<? extends GrantedAuthority> permissionAuthorities =
        permissions.stream()
            .filter(auth -> !auth.trim().isEmpty())
            .map(SimpleGrantedAuthority::new)
            .toList();

    Collection<? extends GrantedAuthority> roleAuthorities =
        roles.stream().map(role -> new SimpleGrantedAuthority("ROLE_" + role)).toList();

    Collection<GrantedAuthority> authorities = new ArrayList<>();
    authorities.addAll(permissionAuthorities);
    authorities.addAll(roleAuthorities);

    User principal = new User(claims.getSubject(), "", authorities);

    return new UsernamePasswordAuthenticationToken(principal, token, authorities);
  }

  @Override
  public Claims validateToken(String authToken) {
    try {
      return jwtParser.parseSignedClaims(authToken).getPayload();
    } catch (Exception e) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get());
    }
  }
}
