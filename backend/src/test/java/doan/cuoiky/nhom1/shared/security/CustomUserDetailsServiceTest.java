package doan.cuoiky.nhom1.shared.security;

import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

class CustomUserDetailsServiceTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @InjectMocks CustomUserDetailsService service;

  @Test
  void loadsUserWithRoles() {
    when(userRepository.findByEmail("a@test.vn"))
        .thenReturn(Optional.of(user(1, "a@test.vn", "ADMIN", "CLIENT")));
    UserDetails details = service.loadUserByUsername("a@test.vn");
    assertThat(details.getUsername()).isEqualTo("a@test.vn");
    assertThat(details.getPassword()).isEqualTo("hash-1");
    assertThat(details.getAuthorities())
        .extracting("authority")
        .containsExactlyInAnyOrder("ADMIN", "CLIENT");
  }

  @ParameterizedTest
  @ValueSource(strings = {" ", "khongco@test.vn"})
  void blankOrUnknownEmailFails(String email) {
    assertThatThrownBy(() -> service.loadUserByUsername(email))
        .isInstanceOf(UsernameNotFoundException.class);
  }
}
