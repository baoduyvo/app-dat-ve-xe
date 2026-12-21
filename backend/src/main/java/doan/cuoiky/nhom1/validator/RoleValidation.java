package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.shared.error.auth.RoleErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleValidation {
  private final RoleRepository roleRepository;

  public Role validateRole(String role) {
    return roleRepository
        .findByRoleName(role)
        .orElseThrow(() -> new BusinessException(RoleErrorCode.ROLE_NOT_FOUND.get()));
  }
}
