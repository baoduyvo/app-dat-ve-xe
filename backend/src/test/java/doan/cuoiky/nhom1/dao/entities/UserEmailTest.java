package doan.cuoiky.nhom1.dao.entities;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class UserEmailTest {

  @Test
  void storesEmailInLowerCase() {
    User user = User.builder().email("A@X.com").build();
    ReflectionTestUtils.invokeMethod(user, "normalizeEmail");
    assertThat(user.getEmail()).isEqualTo("a@x.com");
  }
}
