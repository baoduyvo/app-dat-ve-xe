package doan.cuoiky.nhom1.services.common.jwt;

import io.jsonwebtoken.Claims;
import org.springframework.security.core.Authentication;

public interface JwtService {

  String generateToken(Authentication authentication, long durationMs);

  Claims validateToken(String authToken);

  Authentication getAuthentication(String token);
}
