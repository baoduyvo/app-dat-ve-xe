package doan.cuoiky.nhom1.services.role;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class RoleServiceImplTest extends MockitoTestBase {
  @Mock RoleRepository repository;
  @InjectMocks RoleServiceImpl service;

  @Test
  void findsRoleOrFails() {
    Role role = new Role();
    when(repository.findByRoleName("ADMIN")).thenReturn(Optional.of(role));
    assertThat(service.getRoleByName(DefaultRoleName.ADMIN)).isSameAs(role);
    assertThatThrownBy(() -> service.getRoleByName(DefaultRoleName.DRIVER))
        .isInstanceOf(BusinessException.class);
  }
}
