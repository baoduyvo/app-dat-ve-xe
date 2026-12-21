package doan.cuoiky.nhom1.dao.initializer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.configs.properties.MinioProperties;
import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group1.UserRole;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.repositories.OperatorRepository;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRoleRepository;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.security.crypto.password.PasswordEncoder;

class InitializerTest extends MockitoTestBase {
  @Mock RoleRepository roleRepository;
  @Mock UserRepository userRepository;
  @Mock UserRoleRepository userRoleRepository;
  @Mock OperatorRepository operatorRepository;
  @Mock PasswordEncoder passwordEncoder;
  @Mock MinioClient minioClient;

  @Test
  void seedsRolesOnlyOnce() throws Exception {
    when(roleRepository.findAll()).thenReturn(List.of(), List.of(new Role()));
    RoleSeeder seeder = new RoleSeeder(roleRepository);
    seeder.run(null);
    seeder.run(null);
    ArgumentCaptor<List<Role>> saved = ArgumentCaptor.captor();
    verify(roleRepository, times(1)).saveAll(saved.capture());
    assertThat(saved.getValue())
        .extracting(Role::getRoleName)
        .containsExactly("ADMIN", "CLIENT", "OPERATOR", "DRIVER");
  }

  @Test
  void createsAdminWithAllRoles() throws Exception {
    when(passwordEncoder.encode(anyString())).thenReturn("da-ma-hoa");
    when(roleRepository.findByRoleName(anyString()))
        .thenAnswer(i -> Optional.of(Role.builder().roleName(i.getArgument(0)).build()));
    dataInitializer().run(null);

    ArgumentCaptor<User> admin = ArgumentCaptor.forClass(User.class);
    verify(userRepository).save(admin.capture());
    assertThat(admin.getValue().getPasswordHash()).isEqualTo("da-ma-hoa");
    ArgumentCaptor<UserRole> roles = ArgumentCaptor.forClass(UserRole.class);
    verify(userRoleRepository, times(4)).save(roles.capture());
    assertThat(roles.getAllValues())
        .extracting(r -> r.getRole().getRoleName())
        .containsExactlyInAnyOrder("ADMIN", "CLIENT", "OPERATOR", "DRIVER");
    ArgumentCaptor<Operator> operator = ArgumentCaptor.forClass(Operator.class);
    verify(operatorRepository).save(operator.capture());
    assertThat(operator.getValue().getVerificationStatus()).isEqualTo("APPROVED");
  }

  @Test
  void existingAdminIsNotTouched() throws Exception {
    when(userRepository.existsByEmail(anyString())).thenReturn(true);
    dataInitializer().run(null);
    verify(userRepository, never()).save(any());
    verifyNoInteractions(userRoleRepository, operatorRepository);
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void createsPublicBucketWhenMissing(boolean exists) throws Exception {
    when(minioClient.bucketExists(any())).thenReturn(exists);
    bucketInitializer().run();
    verify(minioClient, times(exists ? 0 : 1)).makeBucket(any(MakeBucketArgs.class));
    verify(minioClient, times(exists ? 0 : 1))
        .setBucketPolicy(argThat(p -> p.config().contains("arn:aws:s3:::anh-test/*")));
  }

  @Test
  void minioDownStopsStartup() throws Exception {
    when(minioClient.bucketExists(any())).thenThrow(new IOException("tat"));
    assertThatThrownBy(() -> bucketInitializer().run())
        .hasMessage("MinIO bucket initialization failed");
  }

  private DataInitializer dataInitializer() {
    return new DataInitializer(
        roleRepository, userRepository, userRoleRepository, passwordEncoder, operatorRepository);
  }

  private MinioBucketInitializer bucketInitializer() {
    MinioProperties properties = new MinioProperties();
    properties.setBucketName("anh-test");
    return new MinioBucketInitializer(minioClient, properties);
  }
}
