package doan.cuoiky.nhom1.services.user;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.operator;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group1.UserRole;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.repositories.OperatorRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRoleRepository;
import doan.cuoiky.nhom1.dtos.mapper.user.UserMapper;
import doan.cuoiky.nhom1.dtos.mapper.user.UserRoleMapper;
import doan.cuoiky.nhom1.dtos.request.auth.ChangePasswordRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.ProfileUpdateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.UserCreateRequestDTO;
import doan.cuoiky.nhom1.services.common.storage.CloudinaryService;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.RoleValidation;
import doan.cuoiky.nhom1.validator.UserValidation;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;

class UserServiceImplTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock PasswordEncoder passwordEncoder;
  @Mock UserRoleRepository userRoleRepository;
  @Mock OperatorRepository operatorRepository;
  @Mock UserValidation userValidation;
  @Mock RoleValidation roleValidation;
  @Mock CloudinaryService cloudinaryService;
  @Spy UserRoleMapper userRoleMapper = Mappers.getMapper(UserRoleMapper.class);
  @Spy UserMapper userMapper = Mappers.getMapper(UserMapper.class);
  @InjectMocks UserServiceImpl service;

  private final User user = user(1, "a@test.vn", "CLIENT");
  private final MockMultipartFile file = new MockMultipartFile("file", new byte[] {1});

  @BeforeEach
  void login() {
    loginAs(service, userRepository, user);
  }

  @Test
  void returnsCurrentUser() {
    var data = service.getCurrentUserLogin().getData();
    assertThat(data.getEmail()).isEqualTo("a@test.vn");
    assertThat(data.getRole()).isEqualTo("CLIENT");
  }

  @Test
  void failsWhenNotLoggedIn() {
    SecurityContextHolder.clearContext();
    assertBusinessError(AuthErrorCode.AUTH_INVALID.get(), () -> service.getCurrentUserLogin());
  }

  @Test
  void failsWhenLoggedInUserNoLongerExists() {
    when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.empty());
    assertBusinessError(UserErrorCode.USER_NOT_FOUND.get(), () -> service.getCurrentUserLogin());
  }

  @Test
  void createClient() {
    Role role = Role.builder().roleName("CLIENT").build();
    when(roleValidation.validateRole("CLIENT")).thenReturn(role);
    when(passwordEncoder.encode("matkhau123")).thenReturn("da-ma-hoa");

    service.create(createRequest("CLIENT", "matkhau123"));

    ArgumentCaptor<UserRole> saved = ArgumentCaptor.forClass(UserRole.class);
    verify(userRoleRepository).save(saved.capture());
    User created = saved.getValue().getUser();
    assertThat(saved.getValue().getRole()).isSameAs(role);
    assertThat(created.getEmail()).isEqualTo("moi@test.vn");
    assertThat(created.getPasswordHash()).isEqualTo("da-ma-hoa");
    assertThat(created.isEmailVerified()).isTrue();
    verify(userRepository).save(created);
    verifyNoInteractions(operatorRepository);
  }

  @Test
  void createOperatorAlsoCreatesOperatorRecord() {
    when(roleValidation.validateRole("operator")).thenReturn(new Role());
    service.create(createRequest("operator", "matkhau123"));
    ArgumentCaptor<Operator> saved = ArgumentCaptor.forClass(Operator.class);
    verify(operatorRepository).save(saved.capture());
    assertThat(saved.getValue().getEmail()).isEqualTo("moi@test.vn");
    assertThat(saved.getValue().getPhone()).isEqualTo("0911111111");
    assertThat(saved.getValue().getUser()).isNotNull();
  }

  @ParameterizedTest
  @NullAndEmptySource
  void createRequiresPassword(String password) {
    assertBusinessError(
        UserErrorCode.PASSWORD_INCORRECT.get(),
        () -> service.create(createRequest("CLIENT", password)));
    verify(userRepository, never()).save(any());
  }

  @Test
  void listReturnsUsers() {
    when(userRepository.findAll(any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(user), PageRequest.of(0, 10), 1));
    var result = service.list(0, 10).getData();
    assertThat(result.getData()).extracting("roleName").containsExactly("CLIENT");
    assertThat(result.getPageableData().getPageNumber()).isEqualTo(1);
  }

  @Test
  void updateProfileKeepsNullFields() {
    when(userRepository.save(user)).thenReturn(user);
    ProfileUpdateRequestDTO request = new ProfileUpdateRequestDTO();
    request.setFullName("Ten Moi");
    var data = service.updateProfile(request).getData();
    assertThat(data.getFullName()).isEqualTo("Ten Moi");
    assertThat(data.getPhoneNumber()).isEqualTo("0900000001");
  }

  @Test
  void updateAvatarReplacesOldImage() {
    user.setAvatarUrl("http://cu.png");
    when(cloudinaryService.uploadAvatar(file, 1L)).thenReturn("http://moi.png");
    assertThat(service.updateAvatar(file).getData().getAvatarUrl()).isEqualTo("http://moi.png");
    verify(cloudinaryService).deleteFileByUrl("http://cu.png");
    verify(userRepository).save(user);
  }

  @Test
  void updateAvatarContinuesWhenOldImageCannotBeDeleted() {
    user.setAvatarUrl("http://cu.png");
    doThrow(new IllegalStateException()).when(cloudinaryService).deleteFileByUrl(anyString());
    when(cloudinaryService.uploadAvatar(file, 1L)).thenReturn("http://moi.png");
    service.updateAvatar(file);
    assertThat(user.getAvatarUrl()).isEqualTo("http://moi.png");
  }

  @Test
  void firstAvatarDeletesNothing() {
    user.setAvatarUrl(null);
    service.updateAvatar(file);
    verify(cloudinaryService, never()).deleteFileByUrl(any());
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {" ", "http://logo-cu.png", "http://loi.png"})
  void updateLogoChangesOperatorAndUser(String oldLogo) {
    Operator operator = operator(20);
    operator.setLogoUrl(oldLogo);
    user.setOperator(operator);
    lenient()
        .doThrow(new IllegalStateException())
        .when(cloudinaryService)
        .deleteFileByUrl("http://loi.png");
    when(cloudinaryService.uploadAvatar(file, 1L)).thenReturn("http://logo.png");
    service.updateOperatorLogoUrl(file);
    assertThat(operator.getLogoUrl()).isEqualTo("http://logo.png");
    assertThat(user.getAvatarUrl()).isEqualTo("http://logo.png");
    verify(operatorRepository).save(operator);
  }

  @Test
  void changePassword() {
    when(passwordEncoder.matches("matkhaucu", "hash-1")).thenReturn(true);
    when(passwordEncoder.encode("matkhaumoi")).thenReturn("hash-moi");
    service.changePassword(passwords("matkhaucu", "matkhaumoi", "matkhaumoi"));
    assertThat(user.getPasswordHash()).isEqualTo("hash-moi");
    verify(userRepository).save(user);
  }

  @Test
  void changePasswordRejectsBadInput() {
    lenient().when(passwordEncoder.matches("matkhaucu", "hash-1")).thenReturn(true);
    assertBusinessError(
        AuthErrorCode.AUTH_INVALID_PASSWORD_CONFIRM.get(),
        () -> service.changePassword(passwords("matkhaucu", "matkhaumoi", "khac")));
    assertBusinessError(
        AuthErrorCode.AUTH_INVALID_OLD_PASSWORD.get(),
        () -> service.changePassword(passwords("sai", "matkhaumoi", "matkhaumoi")));
    assertBusinessError(
        AuthErrorCode.AUTH_INVALID_PASSWORD_SAME.get(),
        () -> service.changePassword(passwords("matkhaucu", "matkhaucu", "matkhaucu")));
    assertThat(user.getPasswordHash()).isEqualTo("hash-1");
  }

  private static ChangePasswordRequestDTO passwords(String old, String next, String confirm) {
    ChangePasswordRequestDTO request = new ChangePasswordRequestDTO();
    request.setOldPassword(old);
    request.setNewPassword(next);
    request.setConfirmPassword(confirm);
    return request;
  }

  private static UserCreateRequestDTO createRequest(String role, String password) {
    UserCreateRequestDTO request = new UserCreateRequestDTO();
    request.setEmail("moi@test.vn");
    request.setPhone("0911111111");
    request.setFullName("Nguoi Moi");
    request.setPassword(password);
    request.setRole(role);
    return request;
  }
}
