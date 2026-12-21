package doan.cuoiky.nhom1.services.common.jwt;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.configs.properties.JwtProperties;
import doan.cuoiky.nhom1.dao.entities.group1.Permission;
import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;

class JwtServiceImplTest extends MockitoTestBase {
  @Mock RoleRepository roleRepository;
  private JwtServiceImpl service;

  @BeforeEach
  void setUp() {
    service = new JwtServiceImpl(properties("a"), roleRepository);
  }

  @Test
  void tokenRoundTrip() {
    Role admin =
        Role.builder()
            .roleName("ADMIN")
            .permissions(
                Set.of(
                    Permission.builder().code("READ_USER").build(),
                    Permission.builder().code(" ").build()))
            .build();
    when(roleRepository.findByRoleName("ADMIN")).thenReturn(Optional.of(admin));

    String token = service.generateToken(login("ADMIN"), 60_000);

    assertThat(service.validateToken(token).getSubject()).isEqualTo("a@test.vn");
    Authentication result = service.getAuthentication(token);
    assertThat(result.getName()).isEqualTo("a@test.vn");
    assertThat(result.getCredentials()).isEqualTo(token);
    assertThat(result.getAuthorities())
        .extracting("authority")
        .containsExactlyInAnyOrder("READ_USER", "ROLE_ADMIN");
  }

  @Test
  void userWithoutRoles() {
    String token = service.generateToken(login(), 60_000);
    assertThat(service.getAuthentication(token).getAuthorities()).isEmpty();
  }

  @Test
  void roleRemovedFromDatabaseInvalidatesToken() {
    String token = service.generateToken(login("CU"), 60_000);
    assertBusinessError(
        AuthErrorCode.AUTH_INVALID_TOKEN.get(), () -> service.getAuthentication(token));
  }

  @Test
  void expiredForgedOrBrokenTokenIsRejected() {
    String expired = service.generateToken(login(), -1000);
    String forged =
        new JwtServiceImpl(properties("b"), roleRepository).generateToken(login(), 60_000);
    for (String token : List.of(expired, forged, "khong.phai.jwt")) {
      assertBusinessError(
          AuthErrorCode.AUTH_INVALID_TOKEN.get(), () -> service.validateToken(token));
    }
  }

  private static JwtProperties properties(String seed) {
    JwtProperties properties = new JwtProperties();
    properties.setBase64Secret(
        Base64.getEncoder().encodeToString(seed.repeat(64).getBytes(StandardCharsets.UTF_8)));
    return properties;
  }

  private static Authentication login(String... roles) {
    return new UsernamePasswordAuthenticationToken(
        "a@test.vn", null, AuthorityUtils.createAuthorityList(roles));
  }
}
