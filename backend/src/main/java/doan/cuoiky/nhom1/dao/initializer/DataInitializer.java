package doan.cuoiky.nhom1.dao.initializer;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group1.UserRole;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.repositories.OperatorRepository;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRoleRepository;
import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;
import doan.cuoiky.nhom1.shared.enums.operator.OperatorStatus;
import java.time.Instant;
import java.util.HashSet;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Profile("!prod")
@Component
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class DataInitializer implements ApplicationRunner {

  private final RoleRepository roleRepository;
  private final UserRepository userRepository;
  private final UserRoleRepository userRoleRepository;
  private final PasswordEncoder passwordEncoder;
  private final OperatorRepository operatorRepository;

  @Override
  public void run(ApplicationArguments args) throws Exception {
    createAccountAdmin();
  }

  public void createAccountAdmin() {
    String username = "Admin";
    String email = "vexeviet@gmail.com";
    String phone = "0123456789";
    String password = "Abcd1234!";
    String fullname = "Admin vexeviet";
    String avatar = "default.png";
    boolean emailVerified = true;
    boolean phoneVerified = true;
    boolean active = true;
    Instant lastLogin = Instant.now();

    if (!userRepository.existsByEmail(email)) {
      log.info("User with email {} already created start !", email);
      User admin =
          User.builder()
              .userName(username)
              .email(email)
              .phoneNumber(phone)
              .passwordHash(passwordEncoder.encode(password))
              .fullName(fullname)
              .avatarUrl(avatar)
              .isEmailVerified(emailVerified)
              .isPhoneVerified(phoneVerified)
              .isActive(active)
              .roles(new HashSet<>())
              .userRolesAssigned(new HashSet<>())
              .lastLogin(lastLogin)
              .build();
      userRepository.save(admin);
      roleRepository
          .findByRoleName(DefaultRoleName.ADMIN.asUpperCase())
          .ifPresent(
              adminRole -> {
                UserRole userRole =
                    UserRole.builder()
                        .user(admin)
                        .role(adminRole)
                        .assignedBy(admin)
                        .assignedAt(Instant.now())
                        .build();
                userRoleRepository.save(userRole);
              });
      roleRepository
          .findByRoleName(DefaultRoleName.CLIENT.asUpperCase())
          .ifPresent(
              adminRole -> {
                UserRole userRole =
                    UserRole.builder()
                        .user(admin)
                        .role(adminRole)
                        .assignedBy(admin)
                        .assignedAt(Instant.now())
                        .build();
                userRoleRepository.save(userRole);
              });
      roleRepository
          .findByRoleName(DefaultRoleName.OPERATOR.asUpperCase())
          .ifPresent(
              adminRole -> {
                UserRole userRole =
                    UserRole.builder()
                        .user(admin)
                        .role(adminRole)
                        .assignedBy(admin)
                        .assignedAt(Instant.now())
                        .build();
                userRoleRepository.save(userRole);
              });
      roleRepository
          .findByRoleName(DefaultRoleName.DRIVER.asUpperCase())
          .ifPresent(
              adminRole -> {
                UserRole userRole =
                    UserRole.builder()
                        .user(admin)
                        .role(adminRole)
                        .assignedBy(admin)
                        .assignedAt(Instant.now())
                        .build();
                userRoleRepository.save(userRole);
              });
      Operator operator = admin.getOperator();
      if (operator == null) {
        operator = Operator.builder().user(admin).build();
      }
      operator.setEmail(email);
      operator.setPhone(phone);
      operator.setIsActive(true);
      operator.setVerificationStatus(OperatorStatus.APPROVED.name());

      operatorRepository.save(operator);
      log.info("User with email {} already created end !", email);
    }
  }
}
