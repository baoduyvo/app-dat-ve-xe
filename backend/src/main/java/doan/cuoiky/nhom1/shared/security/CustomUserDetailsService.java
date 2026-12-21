package doan.cuoiky.nhom1.shared.security;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component("userDetailsService")
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

  private final UserRepository userRepository;

  @Override
  public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

    if (email.isBlank()) {
      throw new UsernameNotFoundException("User with email " + email + " not found!");
    }

    return userRepository
        .findByEmail(email)
        .map(this::createSpringSecurityUser)
        .orElseThrow(
            () -> new UsernameNotFoundException("User with email " + email + " not found!"));
  }

  private User createSpringSecurityUser(doan.cuoiky.nhom1.dao.entities.group1.User user) {

    Set<GrantedAuthority> authorities =
        user.getRoles().stream()
            .map(Role::getRoleName)
            .map(SimpleGrantedAuthority::new)
            .collect(Collectors.toSet());

    return new User(user.getEmail(), user.getPasswordHash(), authorities);
  }
}
