package doan.cuoiky.nhom1.dao.entities;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class UserEmailTest {

  @Test
  void storesEmailInLowerCase() {
    User user = User.builder().email("A@X.com").build();
    ReflectionTestUtils.invokeMethod(user, "normalizeEmail");
    assertThat(user.getEmail()).isEqualTo("a@x.com");
  }

  @Test
  void onlyActiveUsersHaveAccess() {
    User user = User.builder().build();
    assertThat(user.hasAccess()).isTrue();
    user.setIsActive(null);
    assertThat(user.hasAccess()).isTrue();
    user.setIsActive(false);
    assertThat(user.hasAccess()).isFalse();
    user.setIsActive(true);
    user.markDeleted();
    assertThat(user.hasAccess()).isFalse();
  }

  @Test
  void normalizesBothNewAndUpdatedUsers() throws Exception {
    var method = User.class.getDeclaredMethod("normalizeEmail");
    assertThat(method.isAnnotationPresent(PrePersist.class)).isTrue();
    assertThat(method.isAnnotationPresent(PreUpdate.class)).isTrue();
  }
}
