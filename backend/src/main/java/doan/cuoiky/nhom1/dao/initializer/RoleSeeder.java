package doan.cuoiky.nhom1.dao.initializer;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Profile("!prod")
@Component
@RequiredArgsConstructor
@Slf4j
@Order(1)
public class RoleSeeder implements ApplicationRunner {
  private final RoleRepository roleRepository;

  @Override
  public void run(ApplicationArguments args) throws Exception {
    createdRole();
  }

  public void createdRole() {
    if (roleRepository.findAll().isEmpty()) {
      log.info("Creating role started !");
      List<Role> roles =
          List.of(
              Role.builder()
                  .roleName(DefaultRoleName.ADMIN.asUpperCase())
                  .description("Full system administration rights")
                  .build(),
              Role.builder()
                  .roleName(DefaultRoleName.CLIENT.asUpperCase())
                  .description("User accessing and using services")
                  .build(),
              Role.builder()
                  .roleName(DefaultRoleName.OPERATOR.asUpperCase())
                  .description("Operator accessing and using services")
                  .build(),
              Role.builder()
                  .roleName(DefaultRoleName.DRIVER.asUpperCase())
                  .description("Driver receiving and completing trips")
                  .build());
      roleRepository.saveAll(roles);
      log.info("Creating role complete !");
    }
  }
}
