package doan.cuoiky.nhom1.support;

import static org.mockito.Mockito.lenient;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

/** Lớp cha cho test dùng Mockito, kèm giả lập người dùng đang đăng nhập. */
@ExtendWith(MockitoExtension.class)
public abstract class MockitoTestBase {

  @AfterEach
  void clearSecurityContext() {
    SecurityContextHolder.clearContext();
  }

  /** BaseFacade lấy người dùng qua userRepository (field @Autowired) nên phải gán thủ công. */
  protected void loginAs(Object target, UserRepository userRepository, User user) {
    ReflectionTestUtils.setField(target, "userRepository", userRepository);
    SecurityContextHolder.getContext()
        .setAuthentication(
            new UsernamePasswordAuthenticationToken(user.getEmail(), null, List.of()));
    lenient().when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
  }
}
