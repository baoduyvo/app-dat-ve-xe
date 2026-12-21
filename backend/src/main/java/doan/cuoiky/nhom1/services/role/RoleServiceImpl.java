package doan.cuoiky.nhom1.services.role;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;
import doan.cuoiky.nhom1.shared.error.trip.RouteErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j(topic = "Role-SERVICE")
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

  private final RoleRepository roleRepository;

  @Override
  public Role getRoleByName(DefaultRoleName roleName) {
    log.info("getRoleByName {}", roleName);
    return roleRepository
        .findByRoleName(roleName.asUpperCase())
        .orElseThrow(() -> new BusinessException(RouteErrorCode.ROUTE_NOT_FOUND.get()));
  }
}
