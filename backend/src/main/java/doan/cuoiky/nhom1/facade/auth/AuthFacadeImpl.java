package doan.cuoiky.nhom1.facade.auth;

import doan.cuoiky.nhom1.configs.properties.JwtProperties;
import doan.cuoiky.nhom1.dao.entities.group1.*;
import doan.cuoiky.nhom1.dao.repositories.RoleRepository;
import doan.cuoiky.nhom1.dao.repositories.SocialAccountRepository;
import doan.cuoiky.nhom1.dao.repositories.TokenRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.user.UserMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.auth.*;
import doan.cuoiky.nhom1.dtos.reponse.user.SocialUserResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.user.UserLoginResponseDTO;
import doan.cuoiky.nhom1.dtos.request.auth.*;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.services.auth.AppleAuthService;
import doan.cuoiky.nhom1.services.auth.ForgotPasswordService;
import doan.cuoiky.nhom1.services.auth.GoogleAuthService;
import doan.cuoiky.nhom1.services.common.email.EmailService;
import doan.cuoiky.nhom1.services.common.email.VerificationEmailEvent;
import doan.cuoiky.nhom1.services.common.email.WelcomeEmailEvent;
import doan.cuoiky.nhom1.services.common.jwt.JwtService;
import doan.cuoiky.nhom1.services.common.otp.OTPService;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import doan.cuoiky.nhom1.shared.enums.auth.DefaultRoleName;
import doan.cuoiky.nhom1.shared.enums.auth.SocialProvider;
import doan.cuoiky.nhom1.shared.enums.auth.TokenType;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.error.auth.UserErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Component
@Slf4j
@RequiredArgsConstructor
public class AuthFacadeImpl extends BaseFacade implements AuthFacade {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private static final String DEFAULT_FULL_NAME = "Khách hàng";

  private final RoleRepository roleRepository;
  private final TokenRepository tokenRepository;

  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final JwtProperties jwtProperties;
  private final UserMapper userMapper;
  private final AuthenticationManager authenticationManager;
  private final MessageSource messageSource;
  private final ForgotPasswordService forgotPasswordService;

  private final SocialAccountRepository socialAccountRepository;
  private final GoogleAuthService googleAuthService;
  private final AppleAuthService appleAuthService;
  private final EntityManager entityManager;

  private final OTPService otpService;
  private final EmailService emailService;
  private final ApplicationEventPublisher eventPublisher;

  /** Register new user with email and phone number Both email and phone need verification */
  @Override
  @Transactional
  public BaseResponse<RegisterResponseDTO> register(RegisterRequestDTO request) {
    if (!request.getPassword().equals(request.getConfirmPassword())) {
      throw new BusinessException(AuthErrorCode.PASSWORD_NOT_MATCH.get());
    }

    if (userRepository.findByEmail(request.getEmail()).isPresent()) {
      throw new BusinessException(UserErrorCode.USER_EMAIL_ALREADY_EXISTS.get());
    }

    if (userRepository.findByPhoneNumber(request.getPhoneNumber()).isPresent()) {
      throw new BusinessException(UserErrorCode.USER_PHONE_NUMBER_ALREADY_EXISTS.get());
    }

    Role clientRole = getClientRole();

    User user =
        User.builder()
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .phoneNumber(request.getPhoneNumber())
            .fullName(request.getFullName())
            .isEmailVerified(false)
            .isPhoneVerified(false)
            .isDeleted(false)
            .build();

    UserRole userRole =
        UserRole.builder().user(user).role(clientRole).assignedAt(Instant.now()).build();

    user.getUserRolesAssigned().add(userRole);

    userRepository.save(user);

    String otp = otpService.generateOTP();
    Token emailVerificationToken =
        Token.builder()
            .tokenValue(otp)
            .type(TokenType.EMAIL_VERIFICATION)
            .expiresAt(Instant.now().plusMillis(TimeUnit.HOURS.toMillis(24)))
            .isRevoked(false)
            .user(user)
            .build();

    tokenRepository.save(emailVerificationToken);

    eventPublisher.publishEvent(
        new VerificationEmailEvent(user.getEmail(), user.getFullName(), otp));

    RegisterResponseDTO response = userMapper.toRegisterResponseDto(user);

    return BaseResponse.<RegisterResponseDTO>builder()
        .status(HttpStatus.CREATED.value())
        .message(msg("response.register-success"))
        .data(response)
        .build();
  }

  /** Verify email address */
  @Override
  @Transactional
  public BaseResponse<VerifyEmailResponseDTO> verifyEmail(VerifyEmailRequestDTO request) {
    Token token =
        tokenRepository
            .findByTokenValueAndType(request.getOtp(), TokenType.EMAIL_VERIFICATION)
            .orElseThrow(() -> new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get()));

    if (token.isRevoked()) {
      throw new BusinessException(AuthErrorCode.AUTH_EXPIRED_REVOKED_TOKEN.get());
    }

    if (token.getExpiresAt().isBefore(Instant.now())) {
      throw new BusinessException(AuthErrorCode.AUTH_EXPIRED_TOKEN.get());
    }

    User user = token.getUser();

    if (user.isDeleted()) {
      throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
    }

    if (!user.isEmailVerified()) {
      user.setEmailVerified(true);
      userRepository.save(user);
    }

    tokenRepository.revokeByTokenValue(token.getTokenValue());

    BaseResponse<LoginResponseDTO> loginResponse = generateAuthResponse(user);
    String accessToken = loginResponse.getData().getToken().getAccessToken();
    String refreshToken = loginResponse.getData().getToken().getRefreshToken();

    VerifyEmailResponseDTO responseBuilder =
        userMapper.toVerifyEmailResponseDTO(accessToken, refreshToken);

    eventPublisher.publishEvent(new WelcomeEmailEvent(user.getEmail(), user.getFullName()));

    return BaseResponse.<VerifyEmailResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(msg("auth.email-verified-success"))
        .data(responseBuilder)
        .build();
  }

  /** Resend verification email */
  @Override
  @Transactional
  public BaseResponse<Void> resendVerificationEmail(ResendVerificationEmailRequestDTO request) {
    User user =
        userRepository
            .findByEmail(request.getEmail())
            .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND.get()));
    if (user.isEmailVerified()) {
      throw new BusinessException(UserErrorCode.USER_EMAIL_ALREADY_VERIFIED.get());
    }

    tokenRepository.revokeAllByUserUuidAndType(user.getUuid(), TokenType.EMAIL_VERIFICATION);

    String otp = otpService.generateOTP();
    Token token =
        Token.builder()
            .tokenValue(otp)
            .type(TokenType.EMAIL_VERIFICATION)
            .expiresAt(Instant.now().plusMillis(TimeUnit.HOURS.toMillis(24)))
            .isRevoked(false)
            .user(user)
            .build();
    tokenRepository.save(token);

    // Khách đang chờ mã nên gửi trực tiếp: gửi lỗi thì báo ngay và mã cũ vẫn còn dùng được
    emailService.sendVerificationEmail(user.getEmail(), user.getFullName(), otp);

    return BaseResponse.<Void>builder()
        .status(HttpStatus.OK.value())
        .message(msg("auth.verification-email-sent"))
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<LoginResponseDTO> login(LoginRequestDTO request) {

    User user =
        userRepository
            .findByEmail(request.getEmail())
            .orElseThrow(() -> new BusinessException(AuthErrorCode.AUTH_INVALID_INFO.get()));

    if (user.isDeleted()) {
      throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
    }

    if ((user.getRoles().isEmpty() || user.hasRole(DefaultRoleName.CLIENT))
        && !user.isEmailVerified()) {
      throw new BusinessException(AuthErrorCode.AUTH_EMAIL_NOT_VERIFIED.get());
    }

    if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_INFO.get());
    }

    Authentication authentication =
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

    SecurityContextHolder.getContext().setAuthentication(authentication);

    String accessToken = jwtService.generateToken(authentication, jwtProperties.getExpirationMs());
    UUID uuid = UUID.randomUUID();

    String refreshToken = uuid.toString();

    Token token =
        Token.builder()
            .tokenValue(refreshToken)
            .type(TokenType.REFRESH_TOKEN)
            .expiresAt(Instant.now().plusMillis(jwtProperties.getRefreshExpirationMs()))
            .isRevoked(false)
            .user(user)
            .build();

    tokenRepository.save(token);

    UserLoginResponseDTO userInfo = userMapper.toUserLoginResponse(user);
    TokenResponseDTO tokenInfo = getTokenResponse(accessToken, refreshToken);

    LoginResponseDTO response = new LoginResponseDTO(tokenInfo, userInfo);

    return BaseResponse.<LoginResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.SUCCESS)
        .data(response)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<LoginResponseDTO> loginWithSocial(LoginWithSocialRequestDTO request) {
    try {
      SocialUserResponseDTO socialInfo = getSocialUserInfo(request);

      UserSocialAccount socialAccount =
          socialAccountRepository
              .findByProviderAndProviderUserId(
                  SocialProvider.valueOf(socialInfo.getProvider()), socialInfo.getProviderUserId())
              .orElse(null);

      User user;

      if (socialAccount != null) {
        user = socialAccount.getUser();

        // Apple không gửi ảnh và tên, giữ nguyên thông tin đang có
        if (socialInfo.getAvatarUrl() != null) {
          user.setAvatarUrl(socialInfo.getAvatarUrl());
        }
        if (socialInfo.getName() != null) {
          user.setFullName(socialInfo.getName());
        }

        if (user.isDeleted()) {
          throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
        }

        if (!user.isEmailVerified()) {
          throw new BusinessException(AuthErrorCode.AUTH_EMAIL_NOT_VERIFIED.get());
        }

        updateSocialAccountLastLogin(socialAccount);
      } else {
        if (request.getProvider() == SocialProvider.APPLE) {
          socialInfo.setName(
              StringUtils.hasText(request.getFullName())
                  ? request.getFullName().trim()
                  : DEFAULT_FULL_NAME);
        }
        user = findOrCreateUser(socialInfo);
        createSocialAccount(user, socialInfo);
      }

      return generateAuthResponse(user);

    } catch (BusinessException e) {
      throw e;
    } catch (Exception e) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get());
    }
  }

  private SocialUserResponseDTO getSocialUserInfo(LoginWithSocialRequestDTO request)
      throws Exception {
    SocialProvider provider = request.getProvider();
    log.debug("Verifying token for provider: {}", provider);

    SocialUserResponseDTO result;

    switch (provider) {
      case GOOGLE -> {
        try {
          result = googleAuthService.verifyToken(request.getToken());
        } catch (Exception e) {
          log.error("Failed to verify Google token", e);
          throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get());
        }
      }
      case FACEBOOK -> {
        try {
          // result = facebookAuthService.verifyToken(request.getToken());
          result = new SocialUserResponseDTO();
        } catch (Exception e) {
          log.error("Failed to verify Facebook token", e);
          throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get());
        }
      }
      case APPLE -> result = appleAuthService.verifyToken(request.getToken(), request.getNonce());
      default -> {
        log.warn("Unsupported provider: {}", provider);
        throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR.get());
      }
    }

    return result;
  }

  private User findOrCreateUser(SocialUserResponseDTO socialInfo) {
    if (!StringUtils.hasText(socialInfo.getEmail())) {
      throw new BusinessException(AuthErrorCode.AUTH_PROVIDER_EMAIL_NOT_VERIFIED.get());
    }
    return userRepository
        .findByEmail(socialInfo.getEmail())
        .map(this::claimUnverifiedUser)
        .orElseGet(() -> createNewUser(socialInfo));
  }

  /**
   * Google/Apple đã xác nhận khách là chủ email. Tài khoản chưa xác thực có thể do người khác đăng
   * ký trước bằng email này, nên phải bỏ mật khẩu và số điện thoại cũ để họ không vào được nữa.
   */
  private User claimUnverifiedUser(User user) {
    if (user.isEmailVerified() || user.isDeleted()) {
      return user;
    }
    tokenRepository.revokeAllByUserUuidAndType(user.getUuid(), TokenType.EMAIL_VERIFICATION);
    user.setEmailVerified(true);
    // Tài khoản nhà xe, quản trị do admin tạo nên giữ nguyên mật khẩu
    if (user.getRoles().isEmpty() || user.hasRole(DefaultRoleName.CLIENT)) {
      user.setPasswordHash(null);
      if (!user.isPhoneVerified()) {
        user.setPhoneNumber(null);
      }
    }
    return userRepository.save(user);
  }

  private Role getClientRole() {
    return roleRepository
        .findByRoleName(DefaultRoleName.CLIENT.name())
        .orElseThrow(() -> new RuntimeException("Role CLIENT not found"));
  }

  private User createNewUser(SocialUserResponseDTO info) {

    User user = userMapper.toUserFromSocialResponseDTO(info);
    user.getUserRolesAssigned()
        .add(UserRole.builder().user(user).role(getClientRole()).assignedAt(Instant.now()).build());
    userRepository.saveAndFlush(user);

    // Nạp lại để user.getRoles() có vai trò vừa gán, dùng khi tạo token
    entityManager.refresh(user);
    return user;
  }

  private void createSocialAccount(User user, SocialUserResponseDTO info) {
    UserSocialAccount socialAccount =
        UserSocialAccount.builder()
            .user(user)
            .provider(SocialProvider.valueOf(info.getProvider()))
            .providerUserId(info.getProviderUserId())
            .accessToken(info.getAccessToken())
            .refreshToken(info.getRefreshToken())
            .expiresAt(info.getExpiresAt())
            .build();

    socialAccountRepository.save(socialAccount);
  }

  private void updateSocialAccountLastLogin(UserSocialAccount account) {
    socialAccountRepository.save(account);
  }

  private BaseResponse<LoginResponseDTO> generateAuthResponse(User user) {
    List<String> roleNames = user.getRoles().stream().map(Role::getRoleName).toList();

    Collection<? extends GrantedAuthority> authorities =
        roleNames.stream().map(SimpleGrantedAuthority::new).toList();

    if (user.isDeleted()) {
      throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
    }

    Authentication authentication =
        new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);

    SecurityContextHolder.getContext().setAuthentication(authentication);

    String accessToken = jwtService.generateToken(authentication, jwtProperties.getExpirationMs());

    if (accessToken == null) {
      throw new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get());
    }

    int revokedCount = tokenRepository.revokeAllActiveRefreshTokensByUserUuid(user.getUuid());
    if (revokedCount > 0) {
      log.info("Revoked {} old refresh tokens for user: {}", revokedCount, user.getId());
    }

    String refreshTokenValue = UUID.randomUUID().toString();
    Token refreshToken =
        Token.builder()
            .tokenValue(refreshTokenValue)
            .type(TokenType.REFRESH_TOKEN)
            .expiresAt(Instant.now().plusMillis(jwtProperties.getRefreshExpirationMs()))
            .isRevoked(false)
            .user(user)
            .build();

    tokenRepository.save(refreshToken);

    UserLoginResponseDTO userInfo = userMapper.toUserLoginResponse(user);
    TokenResponseDTO tokenInfo = getTokenResponse(accessToken, refreshTokenValue);

    LoginResponseDTO response = new LoginResponseDTO(tokenInfo, userInfo);

    return BaseResponse.<LoginResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.SUCCESS)
        .data(response)
        .build();
  }

  private TokenResponseDTO getTokenResponse(String accessToken, String refreshToken) {
    return TokenResponseDTO.builder()
        .accessToken(accessToken)
        .refreshToken(refreshToken)
        .expires(Instant.now().plusMillis(jwtProperties.getRefreshExpirationMs()))
        .build();
  }

  /**
   * Login with Google OAuth2 authorization code This is called from callback endpoint after Google
   * redirects back
   */
  @Override
  @Transactional
  public BaseResponse<LoginResponseDTO> loginWithGoogleOAuth2(String authorizationCode) {
    User user;
    try {
      SocialUserResponseDTO socialInfo =
          googleAuthService.verifyAuthorizationCode(authorizationCode);

      UserSocialAccount socialAccount =
          socialAccountRepository
              .findByProviderAndProviderUserId(
                  SocialProvider.GOOGLE, socialInfo.getProviderUserId())
              .orElse(null);

      if (socialAccount != null) {
        user = socialAccount.getUser();
        user.setAvatarUrl(socialInfo.getAvatarUrl());
        user.setFullName(socialInfo.getName());

        if (user.isDeleted()) {
          throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
        }

        updateSocialAccountTokens(socialAccount, socialInfo);

      } else {
        user = findOrCreateUser(socialInfo);
        createSocialAccount(user, socialInfo);
      }
      return generateAuthResponse(user);

    } catch (BusinessException e) {
      throw e;

    } catch (Exception e) {
      throw new BusinessException(AuthErrorCode.UNAUTHORIZED_ERROR.get());
    }
  }

  /** Update social account tokens (access token, refresh token) */
  private void updateSocialAccountTokens(UserSocialAccount account, SocialUserResponseDTO info) {
    if (info.getAccessToken() != null) {
      account.setAccessToken(info.getAccessToken());
    }

    if (info.getRefreshToken() != null) {
      account.setRefreshToken(info.getRefreshToken());
    }

    if (info.getExpiresAt() != null) {
      account.setExpiresAt(info.getExpiresAt());
    }

    socialAccountRepository.save(account);
  }

  @Override
  @Transactional
  public BaseResponse<Void> sendOTP(SendOTPRequestDTO request) {
    String phoneNumber = request.getPhoneNumber();

    if (otpService.isPhoneBlocked(phoneNumber)) {
      throw new BusinessException(AuthErrorCode.PHONE_NUMBER_BLOCKED.get());
    }
    String otp = otpService.generateOTP();

    otpService.storeOTP(phoneNumber, otp);

    // whatsappService.sendOTP(phoneNumber, otp);

    return BaseResponse.<Void>builder()
        .status(HttpStatus.OK.value())
        .message(msg("auth.otp-sent"))
        .build();
  }

  /** Verify OTP and login/register */
  @Override
  @Transactional
  public BaseResponse<LoginResponseDTO> verifyOTP(VerifyOTPRequestDTO request) {
    String phoneNumber = request.getPhoneNumber();
    String otp = request.getOtp();

    if (otpService.isPhoneBlocked(phoneNumber)) {
      throw new BusinessException(AuthErrorCode.PHONE_NUMBER_BLOCKED.get());
    }
    if (!otpService.verifyOTP(phoneNumber, otp)) {
      throw new BusinessException(AuthErrorCode.INVALID_OTP.get());
    }

    User user =
        userRepository.findByPhoneNumber(phoneNumber).orElseGet(() -> createUserWithPhone(request));

    if (user.isDeleted()) {
      throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
    }

    if (!user.isPhoneVerified()) {
      user.setPhoneVerified(true);
      userRepository.save(user);
      // whatsappService.sendWelcomeMessage(phoneNumber, user.getFullName());
    }

    BaseResponse<LoginResponseDTO> response = generateAuthResponse(user);

    return BaseResponse.<LoginResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(msg("auth.phone-verified-success"))
        .data(response.getData())
        .build();
  }

  /** Create new user with phone number */
  private User createUserWithPhone(VerifyOTPRequestDTO request) {
    String email = request.getEmail();
    if (email == null || email.isEmpty()) {
      email = request.getPhoneNumber().replaceAll("[^0-9]", "") + "@phone.vexeviet.com";
    }

    User user = userMapper.toUserFromVerifyRequestOTP(request, email);

    return userRepository.save(user);
  }

  @Override
  public BaseResponse<RefreshTokenResponseDTO> refreshToken(RefreshTokenRequestDTO request) {
    String refreshToken = request.getRefreshToken();

    Token token =
        tokenRepository
            .findByTokenValue(refreshToken)
            .orElseThrow(() -> new BusinessException(AuthErrorCode.AUTH_INVALID_TOKEN.get()));

    var isInvalidToken = token.getExpiresAt().isBefore(Instant.now()) || token.isRevoked();
    if (isInvalidToken) {
      throw new BusinessException(AuthErrorCode.AUTH_EXPIRED_REVOKED_TOKEN.get());
    }

    User user = token.getUser();

    if (user.isDeleted()) {

      // revoke token
      tokenRepository.revokeByTokenValue(token.getTokenValue());

      throw new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get());
    }

    // get authorities
    List<String> roleNames = user.getRoles().stream().map(Role::getRoleName).toList();

    Collection<? extends GrantedAuthority> authorities =
        roleNames.stream().map(SimpleGrantedAuthority::new).toList();

    Authentication authentication =
        new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);

    String newAccessToken =
        jwtService.generateToken(authentication, jwtProperties.getExpirationMs());

    // revoke old token
    tokenRepository.revokeByTokenValue(token.getTokenValue());

    // init new token
    String refreshTokenValue = UUID.randomUUID().toString();
    Token newRefreshToken =
        Token.builder()
            .tokenValue(refreshTokenValue)
            .type(TokenType.REFRESH_TOKEN)
            .expiresAt(Instant.now().plusMillis(jwtProperties.getRefreshExpirationMs()))
            .isRevoked(false)
            .user(user)
            .build();

    tokenRepository.save(newRefreshToken);

    RefreshTokenResponseDTO response =
        new RefreshTokenResponseDTO(newAccessToken, refreshTokenValue);

    return BaseResponse.<RefreshTokenResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.SUCCESS)
        .data(response)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<ForgotPasswordResponseDTO> sendResetCodeToEmail(
      ForgotPasswordEmailRequestDTO request) {

    forgotPasswordService.sendResetCodeToEmail(request.getEmail());

    ForgotPasswordResponseDTO data =
        ForgotPasswordResponseDTO.builder().expiresInMinutes(15).build();

    return BaseResponse.<ForgotPasswordResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(msg("auth.password-reset-code-sent"))
        .data(data)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<VerifyCodeResetPasswordResponseDTO> verifyResetCode(
      VerifyResetCodeRequestDTO request) {

    String resetToken = forgotPasswordService.verifyResetCode(request.getCode());

    VerifyCodeResetPasswordResponseDTO data =
        VerifyCodeResetPasswordResponseDTO.builder()
            .resetToken(resetToken)
            .validForMinutes(30)
            .build();

    return BaseResponse.<VerifyCodeResetPasswordResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(msg("auth.reset-code-verified"))
        .data(data)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<ResetPasswordResponseDTO> resetPassword(ResetPasswordRequestDTO request) {

    forgotPasswordService.resetPassword(request);

    ResetPasswordResponseDTO data = ResetPasswordResponseDTO.builder().success(true).build();

    return BaseResponse.<ResetPasswordResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(msg("auth.password-reset-success"))
        .data(data)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<Boolean> logout() {
    User user = getCurrentUser();

    tokenRepository.revokeAllActiveRefreshTokensByUserUuid(user.getUuid());

    return BaseResponse.<Boolean>builder()
        .status(200)
        .message(MessageConst.SUCCESS)
        .data(true)
        .build();
  }

  protected String msg(String key, Object... args) {
    return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
  }
}
