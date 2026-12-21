package doan.cuoiky.nhom1.dao.entities;

import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.dao.entities.group1.Permission;
import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.shared.enums.auth.ActionType;
import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;
import doan.cuoiky.nhom1.shared.enums.auth.ResourceType;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

class EntityTest {

  @Test
  void prePersistFillsMissingAuditFields() {
    Role role = new Role();
    ReflectionTestUtils.invokeMethod(role, "prePersist");
    assertThat(role.getUuid()).isNotNull();
    assertThat(role.getCreatedAt()).isNotNull();
    assertThat(role.getUpdatedAt()).isNotNull();
  }

  @Test
  void prePersistKeepsExistingValues() {
    UUID uuid = UUID.randomUUID();
    Role role = Role.builder().uuid(uuid).createdAt(Instant.EPOCH).updatedAt(Instant.EPOCH).build();
    ReflectionTestUtils.invokeMethod(role, "prePersist");
    assertThat(role.getUuid()).isEqualTo(uuid);
    assertThat(role.getCreatedAt()).isEqualTo(Instant.EPOCH);
    assertThat(role.getUpdatedAt()).isEqualTo(Instant.EPOCH);
  }

  @ParameterizedTest
  @ValueSource(strings = {"preUpdate", "preRemove"})
  void updateAndRemoveRefreshUpdatedAt(String callback) {
    Role role = Role.builder().updatedAt(Instant.EPOCH).build();
    ReflectionTestUtils.invokeMethod(role, callback);
    assertThat(role.getUpdatedAt()).isAfter(Instant.EPOCH);
  }

  @Test
  void softDelete() {
    Role role = new Role();
    assertThat(role.isDeleted()).isFalse();
    role.markDeleted();
    assertThat(role.isDeleted()).isTrue();
  }

  @Test
  void hasRoleIgnoresCase() {
    User user = user(1, "a@test.vn", "admin");
    assertThat(user.hasRole(DefaultRoleName.ADMIN)).isTrue();
    assertThat(user.hasRole(DefaultRoleName.CLIENT)).isFalse();
  }

  @Test
  void permissionCode() {
    assertThat(Permission.buildCode(ActionType.READ, ResourceType.USER)).isEqualTo("READ_USER");
  }
}
