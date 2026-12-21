package doan.cuoiky.nhom1.services.role;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;

public interface RoleService {
  Role getRoleByName(DefaultRoleName roleName);
}
