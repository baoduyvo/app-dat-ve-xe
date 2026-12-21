package doan.cuoiky.nhom1.facade.auth;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.configs.properties.JwtProperties;
import doan.cuoiky.nhom1.configs.properties.OTPProperties;
import doan.cuoiky.nhom1.dao.entities.group1.Role;
import doan.cuoiky.nhom1.dao.entities.group1.Token;
import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group1.UserRole;
import doan.cuoiky.nhom1.dao.entities.group1.UserSocialAccount;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.dao.repositories.SocialAccountRepository;
import doan.cuoiky.nhom1.dao.repositories.TokenRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.user.UserMapper;
import doan.cuoiky.nhom1.dtos.reponse.user.SocialUserResponseDTO;
import doan.cuoiky.nhom1.dtos.request.auth.ForgotPasswordEmailRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.LoginRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.LoginWithSocialRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.RefreshTokenRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.RegisterRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.ResendVerificationEmailRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.ResetPasswordRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.SendOTPRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.VerifyEmailRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.VerifyOTPRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.VerifyResetCodeRequestDTO;
import doan.cuoiky.nhom1.services.auth.AppleAuthService;
import doan.cuoiky.nhom1.services.auth.EmailCodeService;
import doan.cuoiky.nhom1.services.auth.ForgotPasswordService;
import doan.cuoiky.nhom1.services.auth.GoogleAuthService;
import doan.cuoiky.nhom1.services.common.email.EmailService;
import doan.cuoiky.nhom1.services.common.email.VerificationEmailEvent;
import doan.cuoiky.nhom1.services.common.email.WelcomeEmailEvent;
import doan.cuoiky.nhom1.services.common.jwt.JwtService;
import doan.cuoiky.nhom1.services.common.otp.OTPService;
import doan.cuoiky.nhom1.services.common.otp.OTPServiceImpl;
import doan.cuoiky.nhom1.shared.enums.auth.SocialProvider;
import doan.cuoiky.nhom1.shared.enums.auth.TokenType;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import jakarta.persistence.EntityManager;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.MessageSource;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

class AuthFacadeImplTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock RoleRepository roleRepository;
  @Mock TokenRepository tokenRepository;
  @Mock PasswordEncoder passwordEncoder;
  @Mock JwtService jwtService;
  @Mock AuthenticationManager authenticationManager;
  @Mock MessageSource messageSource;
  @Mock ForgotPasswordService forgotPasswordService;
  @Mock EmailCodeService emailCodeService;
  @Mock SocialAccountRepository socialAccountRepository;
  @Mock GoogleAuthService googleAuthService;
  @Mock AppleAuthService appleAuthService;
  @Mock EntityManager entityManager;
  @Mock OTPService otpService;
  @Mock EmailService emailService;
  @Mock ApplicationEventPublisher eventPublisher;
  @Spy UserMapper userMapper = Mappers.getMapper(UserMapper.class);
  @Spy JwtProperties jwtProperties = new JwtProperties();
  @InjectMocks AuthFacadeImpl facade;

  private final User user = user(1, "a@test.vn", "CLIENT");

  @BeforeEach
  void setUp() {
    ReflectionTestUtils.setField(facade, "userRepository", userRepository);
    jwtProperties.setExpirationMs(1000L);
    jwtProperties.setRefreshExpirationMs(60_000L);
    lenient().when(jwtService.generateToken(any(), anyLong())).thenReturn("access");
    lenient().when(userRepository.save(any())).thenAnswer(i -> i.getArgument(0));
  }

  @Nested
  class Register {
    private final RegisterRequestDTO request =
        RegisterRequestDTO.builder()
            .email("moi@test.vn")
            .password("matkhau123")
            .confirmPassword("matkhau123")
            .phoneNumber("0911111111")
            .fullName("Nguoi Moi")
            .build();

    @Test
    void createsClientAndSendsOtp() {
      Role role = Role.builder().roleName("CLIENT").build();
      when(roleRepository.findByRoleName("CLIENT")).thenReturn(Optional.of(role));
      when(passwordEncoder.encode("matkhau123")).thenReturn("da-ma-hoa");
      when(emailCodeService.issue(
              any(), eq(TokenType.EMAIL_VERIFICATION), eq(Duration.ofHours(24))))
          .thenReturn("123456");

      var response = facade.register(request);

      assertThat(response.getStatus()).isEqualTo(201);
      assertThat(response.getData().getEmail()).isEqualTo("moi@test.vn");
      ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
      verify(userRepository).save(saved.capture());
      assertThat(saved.getValue().getPasswordHash()).isEqualTo("da-ma-hoa");
      assertThat(saved.getValue().isEmailVerified()).isFalse();
      assertThat(saved.getValue().getUserRolesAssigned())
          .extracting(UserRole::getRole)
          .containsExactly(role);
      verify(eventPublisher)
          .publishEvent(new VerificationEmailEvent("moi@test.vn", "Nguoi Moi", "123456"));
      verifyNoInteractions(emailService);
    }

    @Test
    void rejectsBadInput() {
      when(userRepository.findByPhoneNumber("0911111111")).thenReturn(Optional.of(user));
      assertBusinessError(
          UserErrorCode.USER_PHONE_NUMBER_ALREADY_EXISTS.get(), () -> facade.register(request));
      when(userRepository.findByEmail("moi@test.vn")).thenReturn(Optional.of(user));
      assertBusinessError(
          UserErrorCode.USER_EMAIL_ALREADY_EXISTS.get(), () -> facade.register(request));
      request.setConfirmPassword("khac");
      assertBusinessError(AuthErrorCode.PASSWORD_NOT_MATCH.get(), () -> facade.register(request));
      verify(userRepository, never()).save(any());
    }

    @Test
    void failsWhenClientRoleIsMissing() {
      assertThatThrownBy(() -> facade.register(request)).hasMessage("Role CLIENT not found");
    }
  }

  @Nested
  class VerifyEmail {
    private final VerifyEmailRequestDTO request = new VerifyEmailRequestDTO("a@test.vn", "123456");

    @BeforeEach
    void setUp() {
      lenient()
          .when(emailCodeService.verify("a@test.vn", "123456", TokenType.EMAIL_VERIFICATION))
          .thenReturn(user);
    }

    @Test
    void verifiesAndLogsIn() {
      user.setEmailVerified(false);
      var data = facade.verifyEmail(request).getData();
      assertThat(user.isEmailVerified()).isTrue();
      assertThat(data.isEmailVerified()).isTrue();
      assertThat(data.getAccessToken()).isEqualTo("access");
      assertThat(data.getRefreshToken()).isNotBlank();
      verify(eventPublisher).publishEvent(new WelcomeEmailEvent("a@test.vn", "User 1"));
      verifyNoInteractions(emailService);
    }

    @Test
    void alreadyVerifiedUserIsNotSavedAgain() {
      facade.verifyEmail(request);
      verify(userRepository, never()).save(any());
    }

    @Test
    void wrongCodeChangesNothing() {
      user.setEmailVerified(false);
      when(emailCodeService.verify("a@test.vn", "123456", TokenType.EMAIL_VERIFICATION))
          .thenThrow(new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get()));
      assertBusinessError(
          AuthErrorCode.AUTH_INVALID_TOKEN.get(), () -> facade.verifyEmail(request));
      assertThat(user.isEmailVerified()).isFalse();
      verifyNoInteractions(eventPublisher, jwtService);
    }
  }

  @Nested
  class ResendVerification {
    private final ResendVerificationEmailRequestDTO request =
        new ResendVerificationEmailRequestDTO("a@test.vn");

    @Test
    void sendsNewCode() {
      user.setEmailVerified(false);
      when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
      when(emailCodeService.issue(user, TokenType.EMAIL_VERIFICATION, Duration.ofHours(24)))
          .thenReturn("654321");
      facade.resendVerificationEmail(request);
      verify(emailService).sendVerificationEmail("a@test.vn", "User 1", "654321");
    }

    @Test
    void rejectsUnknownOrVerifiedUser() {
      assertBusinessError(
          UserErrorCode.USER_NOT_FOUND.get(), () -> facade.resendVerificationEmail(request));
      when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
      assertBusinessError(
          UserErrorCode.USER_EMAIL_ALREADY_VERIFIED.get(),
          () -> facade.resendVerificationEmail(request));
    }
  }

  @Nested
  class Login {
    private final LoginRequestDTO request = new LoginRequestDTO();

    @BeforeEach
    void setUp() {
      request.setEmail("a@test.vn");
      request.setPassword("matkhau123");
      lenient().when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
      lenient().when(passwordEncoder.matches("matkhau123", "hash-1")).thenReturn(true);
    }

    @Test
    void returnsAccessAndRefreshToken() {
      var data = facade.login(request).getData();
      assertThat(data.getToken().getAccessToken()).isEqualTo("access");
      assertThat(data.getUser().getRole()).isEqualTo("CLIENT");
      Token refresh = savedToken();
      assertThat(refresh.getType()).isEqualTo(TokenType.REFRESH_TOKEN);
      assertThat(refresh.getTokenValue()).isEqualTo(data.getToken().getRefreshToken());
    }

    @Test
    void wrongPassword() {
      request.setPassword("sai");
      assertRejected(AuthErrorCode.AUTH_INVALID_INFO);
      verifyNoInteractions(authenticationManager);
    }

    @Test
    void unknownEmailLooksLikeWrongPassword() {
      when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.empty());
      assertRejected(AuthErrorCode.AUTH_INVALID_INFO);
    }

    @Test
    void clientMustVerifyEmail() {
      user.setEmailVerified(false);
      assertRejected(AuthErrorCode.AUTH_EMAIL_NOT_VERIFIED);
      user.setRoles(Set.of());
      assertRejected(AuthErrorCode.AUTH_EMAIL_NOT_VERIFIED);
    }

    @Test
    void operatorMayLoginWithoutVerifiedEmail() {
      user.setRoles(Set.of(Role.builder().roleName("OPERATOR").build()));
      user.setEmailVerified(false);
      assertThat(facade.login(request).getStatus()).isEqualTo(200);
    }

    @Test
    void deletedOrLockedUser() {
      user.setIsActive(false);
      assertRejected(AuthErrorCode.AUTH_INACTIVE_USER);
      user.setIsActive(true);
      user.markDeleted();
      assertRejected(AuthErrorCode.AUTH_INACTIVE_USER);
    }

    private void assertRejected(AuthErrorCode expected) {
      assertBusinessError(expected.get(), () -> facade.login(request));
    }
  }

  @Nested
  class LoginWithSocial {
    private final LoginWithSocialRequestDTO request =
        new LoginWithSocialRequestDTO("google-token", SocialProvider.GOOGLE, null, null);
    private final UserSocialAccount account = UserSocialAccount.builder().user(user).build();

    private void googleReturns(String email) {
      when(googleAuthService.verifyToken("google-token")).thenReturn(socialUser(email));
    }

    private void accountExists() {
      when(socialAccountRepository.findByProviderAndProviderUserId(SocialProvider.GOOGLE, "G1"))
          .thenReturn(Optional.of(account));
    }

    @Test
    void existingAccountUpdatesProfile() {
      googleReturns("a@test.vn");
      accountExists();
      var data = facade.loginWithSocial(request).getData();
      assertThat(data.getToken().getAccessToken()).isEqualTo("access");
      assertThat(user.getFullName()).isEqualTo("Ten Google");
      assertThat(user.getAvatarUrl()).isEqualTo("http://anh.png");
      verify(socialAccountRepository).save(account);
    }

    @Test
    void linksToUserWithSameEmail() {
      googleReturns("a@test.vn");
      when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
      facade.loginWithSocial(request);
      ArgumentCaptor<UserSocialAccount> saved = ArgumentCaptor.forClass(UserSocialAccount.class);
      verify(socialAccountRepository).save(saved.capture());
      assertThat(saved.getValue().getUser()).isSameAs(user);
      assertThat(saved.getValue().getProviderUserId()).isEqualTo("G1");
      verify(userRepository, never()).save(any());
    }

    @Test
    void createsClientWhenNoneMatches() {
      Role role = clientRoleExists();
      googleReturns("moi@test.vn");
      facade.loginWithSocial(request);
      User created = createdUser();
      assertThat(created.getFullName()).isEqualTo("Ten Google");
      assertThat(created.isEmailVerified()).isTrue();
      assertThat(created.getUserRolesAssigned())
          .extracting(UserRole::getRole)
          .containsExactly(role);
      verify(entityManager).refresh(created);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {""})
    void cannotCreateUserWithoutEmail(String email) {
      googleReturns(email);
      assertBusinessError(
          AuthErrorCode.AUTH_PROVIDER_EMAIL_NOT_VERIFIED.get(),
          () -> facade.loginWithSocial(request));
      verify(userRepository, never()).saveAndFlush(any());
    }

    @Test
    void ownerOfEmailTakesOverUnverifiedAccount() {
      googleReturns("a@test.vn");
      when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
      user.setEmailVerified(false);
      user.setPhoneNumber("0911111111");
      facade.loginWithSocial(request);
      assertThat(user.isEmailVerified()).isTrue();
      assertThat(user.getPasswordHash()).isNull();
      assertThat(user.getPhoneNumber()).isNull();
      verify(tokenRepository)
          .revokeAllByUserUuidAndType(user.getUuid(), TokenType.EMAIL_VERIFICATION);
    }

    @Test
    void unverifiedOperatorKeepsPassword() {
      googleReturns("a@test.vn");
      when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
      user.setRoles(Set.of(Role.builder().roleName("OPERATOR").build()));
      user.setEmailVerified(false);
      facade.loginWithSocial(request);
      assertThat(user.isEmailVerified()).isTrue();
      assertThat(user.getPasswordHash()).isEqualTo("hash-1");
    }

    @Test
    void appleKeepsNameAndAvatarOfExistingAccount() {
      appleReturns("a@test.vn");
      when(socialAccountRepository.findByProviderAndProviderUserId(SocialProvider.APPLE, "A1"))
          .thenReturn(Optional.of(account));
      user.setAvatarUrl("http://cu.png");
      request.setFullName("Ten Khac");
      facade.loginWithSocial(request);
      assertThat(user.getFullName()).isEqualTo("User 1");
      assertThat(user.getAvatarUrl()).isEqualTo("http://cu.png");
    }

    @ParameterizedTest
    @CsvSource(
        value = {"' Nguyen An ', Nguyen An", "' ', Khách hàng", "null, Khách hàng"},
        nullValues = "null")
    void appleNameComesFromTheApp(String name, String expected) {
      clientRoleExists();
      appleReturns("moi@test.vn");
      request.setFullName(name);
      facade.loginWithSocial(request);
      assertThat(createdUser().getFullName()).isEqualTo(expected);
      assertThat(createdUser().getAvatarUrl()).isEqualTo("default.png");
    }

    @Test
    void appleErrorIsReportedAsIs() {
      request.setProvider(SocialProvider.APPLE);
      when(appleAuthService.verifyToken("google-token", null))
          .thenThrow(new BusinessException(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get()));
      assertBusinessError(
          AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get(),
          () -> facade.loginWithSocial(request));
    }

    private void appleReturns(String email) {
      request.setProvider(SocialProvider.APPLE);
      request.setNonce("n");
      when(appleAuthService.verifyToken("google-token", "n"))
          .thenReturn(
              SocialUserResponseDTO.builder()
                  .provider("APPLE")
                  .providerUserId("A1")
                  .email(email)
                  .build());
    }

    private User createdUser() {
      ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
      verify(userRepository, atLeastOnce()).saveAndFlush(saved.capture());
      return saved.getValue();
    }

    @Test
    void rejectsLockedUserWithOrWithoutLinkedAccount() {
      googleReturns("a@test.vn");
      user.setIsActive(false);
      when(userRepository.findByEmail("a@test.vn")).thenReturn(Optional.of(user));
      assertBusinessError(
          AuthErrorCode.AUTH_INACTIVE_USER.get(), () -> facade.loginWithSocial(request));
      accountExists();
      assertBusinessError(
          AuthErrorCode.AUTH_INACTIVE_USER.get(), () -> facade.loginWithSocial(request));
      verifyNoInteractions(jwtService);
    }

    @Test
    void rejectsUnverifiedOrDeletedUser() {
      googleReturns("a@test.vn");
      accountExists();
      user.setEmailVerified(false);
      assertBusinessError(
          AuthErrorCode.AUTH_EMAIL_NOT_VERIFIED.get(), () -> facade.loginWithSocial(request));
      user.markDeleted();
      assertBusinessError(
          AuthErrorCode.AUTH_INACTIVE_USER.get(), () -> facade.loginWithSocial(request));
    }

    @Test
    void invalidGoogleToken() {
      when(googleAuthService.verifyToken("google-token")).thenThrow(new RuntimeException());
      assertBusinessError(
          AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get(),
          () -> facade.loginWithSocial(request));
    }

    @Test
    void facebookIsNotSupportedYet() {
      request.setProvider(SocialProvider.FACEBOOK);
      assertBusinessError(
          AuthErrorCode.AUTH_INVALID_TOKEN.get(), () -> facade.loginWithSocial(request));
    }

    @Test
    void failsWhenNoAccessTokenIsGenerated() {
      googleReturns("a@test.vn");
      accountExists();
      when(jwtService.generateToken(any(), anyLong())).thenReturn(null);
      assertBusinessError(
          AuthErrorCode.AUTH_INVALID_TOKEN.get(), () -> facade.loginWithSocial(request));
    }
  }

  @Nested
  class LoginWithGoogleCode {
    private final UserSocialAccount account =
        UserSocialAccount.builder().user(user).accessToken("cu").refreshToken("cu").build();

    @Test
    void updatesStoredTokens() {
      when(googleAuthService.verifyAuthorizationCode("code")).thenReturn(socialUser("a@test.vn"));
      when(socialAccountRepository.findByProviderAndProviderUserId(SocialProvider.GOOGLE, "G1"))
          .thenReturn(Optional.of(account));
      when(tokenRepository.revokeAllActiveRefreshTokensByUserUuid(user.getUuid())).thenReturn(2);
      facade.loginWithGoogleOAuth2("code");
      assertThat(account.getAccessToken()).isEqualTo("g-access");
      assertThat(account.getRefreshToken()).isEqualTo("g-refresh");
      assertThat(account.getExpiresAt()).isEqualTo(Instant.EPOCH);
    }

    @Test
    void keepsStoredTokensWhenGoogleSendsNone() {
      SocialUserResponseDTO info = socialUser("a@test.vn");
      info.setAccessToken(null);
      info.setRefreshToken(null);
      info.setExpiresAt(null);
      when(googleAuthService.verifyAuthorizationCode("code")).thenReturn(info);
      when(socialAccountRepository.findByProviderAndProviderUserId(SocialProvider.GOOGLE, "G1"))
          .thenReturn(Optional.of(account));
      facade.loginWithGoogleOAuth2("code");
      assertThat(account.getAccessToken()).isEqualTo("cu");
      assertThat(account.getRefreshToken()).isEqualTo("cu");

      user.markDeleted();
      assertBusinessError(
          AuthErrorCode.AUTH_INACTIVE_USER.get(), () -> facade.loginWithGoogleOAuth2("code"));
    }

    @Test
    void createsNewUser() {
      clientRoleExists();
      when(googleAuthService.verifyAuthorizationCode("code")).thenReturn(socialUser("moi@test.vn"));
      assertThat(facade.loginWithGoogleOAuth2("code").getData().getUser().getEmail())
          .isEqualTo("moi@test.vn");
      verify(socialAccountRepository).save(any());
    }

    @Test
    void unexpectedErrorIsUnauthorized() {
      when(googleAuthService.verifyAuthorizationCode("code")).thenThrow(new RuntimeException());
      assertBusinessError(
          AuthErrorCode.UNAUTHORIZED_ERROR.get(), () -> facade.loginWithGoogleOAuth2("code"));
    }
  }

  @Nested
  class Otp {
    private final VerifyOTPRequestDTO request =
        VerifyOTPRequestDTO.builder().phoneNumber("0900000001").otp("123456").build();

    @Test
    void sendStoresOtp() {
      when(otpService.generateOTP()).thenReturn("123456");
      facade.sendOTP(new SendOTPRequestDTO("0900000001"));
      verify(otpService).storeOTP("0900000001", "123456");
    }

    @Test
    void blockedPhoneCanNeitherSendNorVerify() {
      when(otpService.isPhoneBlocked("0900000001")).thenReturn(true);
      assertBusinessError(
          AuthErrorCode.PHONE_NUMBER_BLOCKED.get(),
          () -> facade.sendOTP(new SendOTPRequestDTO("0900000001")));
      assertBusinessError(
          AuthErrorCode.PHONE_NUMBER_BLOCKED.get(), () -> facade.verifyOTP(request));
    }

    @Test
    void wrongOtp() {
      assertBusinessError(AuthErrorCode.INVALID_OTP.get(), () -> facade.verifyOTP(request));
    }

    @Test
    void existingUserBecomesPhoneVerified() {
      when(otpService.verifyOTP("0900000001", "123456")).thenReturn(true);
      when(userRepository.findByPhoneNumber("0900000001")).thenReturn(Optional.of(user));
      assertThat(facade.verifyOTP(request).getData().getToken().getAccessToken())
          .isEqualTo("access");
      assertThat(user.isPhoneVerified()).isTrue();

      user.markDeleted();
      assertBusinessError(AuthErrorCode.AUTH_INACTIVE_USER.get(), () -> facade.verifyOTP(request));
    }

    @ParameterizedTest
    @CsvSource(
        value = {
          "NULL,0900000001@phone.vexeviet.com",
          "'',0900000001@phone.vexeviet.com",
          "rieng@test.vn,rieng@test.vn"
        },
        nullValues = "NULL")
    void newPhoneCreatesUser(String email, String expectedEmail) {
      request.setEmail(email);
      when(otpService.verifyOTP("0900000001", "123456")).thenReturn(true);
      assertThat(facade.verifyOTP(request).getData().getUser().getEmail()).isEqualTo(expectedEmail);
    }

    @Test
    void phoneIsBlockedAfterThreeWrongCodes() {
      OTPServiceImpl realOtp = new OTPServiceImpl(new OTPProperties());
      ReflectionTestUtils.setField(facade, "otpService", realOtp);
      realOtp.storeOTP("0900000001", "999999");
      for (int i = 0; i < 3; i++) {
        assertBusinessError(AuthErrorCode.INVALID_OTP.get(), () -> facade.verifyOTP(request));
      }
      assertBusinessError(
          AuthErrorCode.PHONE_NUMBER_BLOCKED.get(), () -> facade.verifyOTP(request));
    }
  }

  @Nested
  class RefreshToken {
    private final RefreshTokenRequestDTO request = new RefreshTokenRequestDTO("cu");
    private Token token;

    @BeforeEach
    void setUp() {
      token = token("cu", TokenType.REFRESH_TOKEN);
      when(tokenRepository.findByTokenValueAndType("cu", TokenType.REFRESH_TOKEN))
          .thenReturn(Optional.of(token));
    }

    @Test
    void rotatesRefreshToken() {
      var data = facade.refreshToken(request).getData();
      assertThat(data.getNewAccessToken()).isEqualTo("access");
      assertThat(data.getRefreshToken()).isNotEqualTo("cu");
      assertThat(savedToken().getTokenValue()).isEqualTo(data.getRefreshToken());
      verify(tokenRepository).revokeByTokenValue("cu");
    }

    @Test
    void rejectsInvalidToken() {
      user.setIsActive(false);
      assertRejected(AuthErrorCode.AUTH_INACTIVE_USER);
      user.setIsActive(true);
      user.markDeleted();
      assertRejected(AuthErrorCode.AUTH_INACTIVE_USER);
      token.setRevoked(true);
      assertRejected(AuthErrorCode.AUTH_EXPIRED_REVOKED_TOKEN);
      token.setExpiresAt(inHours(-1));
      assertRejected(AuthErrorCode.AUTH_EXPIRED_REVOKED_TOKEN);
      when(tokenRepository.findByTokenValueAndType("cu", TokenType.REFRESH_TOKEN))
          .thenReturn(Optional.empty());
      assertRejected(AuthErrorCode.AUTH_INVALID_TOKEN);
    }

    private void assertRejected(AuthErrorCode expected) {
      assertBusinessError(expected.get(), () -> facade.refreshToken(request));
    }
  }

  @Test
  void forgotPasswordFlow() {
    when(forgotPasswordService.verifyResetCode("a@test.vn", "123456")).thenReturn("reset");
    var reset =
        ResetPasswordRequestDTO.builder()
            .resetToken("reset")
            .newPassword("matkhaumoi")
            .confirmNewPassword("matkhaumoi")
            .build();

    assertThat(
            facade
                .sendResetCodeToEmail(new ForgotPasswordEmailRequestDTO("a@test.vn"))
                .getData()
                .getExpiresInMinutes())
        .isEqualTo(15);
    assertThat(
            facade
                .verifyResetCode(new VerifyResetCodeRequestDTO("a@test.vn", "123456"))
                .getData()
                .getResetToken())
        .isEqualTo("reset");
    assertThat(facade.resetPassword(reset).getData().getSuccess()).isTrue();

    verify(forgotPasswordService).sendResetCodeToEmail("a@test.vn");
    verify(forgotPasswordService).resetPassword(reset);
  }

  @Test
  void logoutRevokesRefreshTokens() {
    loginAs(facade, userRepository, user);
    assertThat(facade.logout().getData()).isTrue();
    verify(tokenRepository).revokeAllActiveRefreshTokensByUserUuid(user.getUuid());
  }

  private Token savedToken() {
    ArgumentCaptor<Token> saved = ArgumentCaptor.forClass(Token.class);
    verify(tokenRepository).save(saved.capture());
    return saved.getValue();
  }

  private Token token(String value, TokenType type) {
    return Token.builder().tokenValue(value).type(type).expiresAt(inHours(1)).user(user).build();
  }

  private Role clientRoleExists() {
    Role role = Role.builder().roleName("CLIENT").build();
    when(roleRepository.findByRoleName("CLIENT")).thenReturn(Optional.of(role));
    return role;
  }

  private static SocialUserResponseDTO socialUser(String email) {
    return SocialUserResponseDTO.builder()
        .provider("GOOGLE")
        .providerUserId("G1")
        .email(email)
        .name("Ten Google")
        .avatarUrl("http://anh.png")
        .accessToken("g-access")
        .refreshToken("g-refresh")
        .expiresAt(Instant.EPOCH)
        .build();
  }
}
