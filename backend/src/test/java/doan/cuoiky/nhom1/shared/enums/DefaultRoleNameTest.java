package doan.cuoiky.nhom1.shared.enums;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;
import org.junit.jupiter.api.Test;

class DefaultRoleNameTest {

  @Test
  void formatsRoleName() {
    assertThat(DefaultRoleName.ADMIN.asLowerCase()).isEqualTo("admin");
    assertThat(DefaultRoleName.ADMIN.asUpperCase()).isEqualTo("ADMIN");
    assertThat(DefaultRoleName.ADMIN.asCapitalized()).isEqualTo("Admin");
  }
}
