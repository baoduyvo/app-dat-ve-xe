package doan.cuoiky.nhom1.controllers.auth;

import doan.cuoiky.nhom1.configs.properties.BaseUrlProperties;
import doan.cuoiky.nhom1.configs.properties.CookieProperties;
import doan.cuoiky.nhom1.configs.properties.JwtProperties;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.auth.*;
import doan.cuoiky.nhom1.dtos.request.auth.*;
import doan.cuoiky.nhom1.facade.auth.AuthFacade;
import doan.cuoiky.nhom1.services.auth.OAuthStateService;
import doan.cuoiky.nhom1.services.auth.RegistrationGuard;
import doan.cuoiky.nhom1.services.auth.oauth.OAuthProviderHandler;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import doan.cuoiky.nhom1.shared.annotation.RateLimit;
import doan.cuoiky.nhom1.shared.enums.auth.SocialProvider;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.shared.util.EmailUtils;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "01 - Auth - Authentication Management", description = "Authentication API")
public class AuthController {

  private final AuthFacade authFacade;
  private final RegistrationGuard registrationGuard;

  private final JwtProperties jwtProperties;
  private final OAuthStateService oauthStateService;

  private final CookieProperties cookieProperties;
  private final BaseUrlProperties baseUrlProperties;
  private final Map<String, OAuthProviderHandler> handlers;

  /** Register new user with email and phone */
  @Operation(
      summary = "[GUEST] Register",
      description =
          "Register new user account with email and phone number. Both require verification.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "201", description = "Registration successful"),
        @ApiResponse(
            responseCode = "403",
            description = "AUTH.040: resend with captchaToken, too many registrations"),
        @ApiResponse(responseCode = "429", description = "More than 5 registrations/hour per IP"),
      })
  @PostMapping("/register")
  @ApiOrder(value = 1)
  public ResponseEntity<BaseResponse<RegisterResponseDTO>> register(
      @Valid @RequestBody RegisterRequestDTO request, HttpServletRequest httpRequest) {

    registrationGuard.check(httpRequest, request.getCaptchaToken());
    BaseResponse<RegisterResponseDTO> response = authFacade.register(request);
    return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @Operation(summary = "[GUEST]_Login", description = "Login with email and password")
  @PostMapping("/login")
  @ApiOrder(value = 2)
  public ResponseEntity<BaseResponse<LoginResponseDTO>> login(
      @Valid @RequestBody LoginRequestDTO request) {

    return ResponseEntity.ok(authFacade.login(request));
  }

  /**
   * Login with social provider (Google, Apple, WeChat) Use case: Frontend đã có ID
   * Token/Authorization Code từ social provider
   */
  @Operation(summary = "[GUEST] Login with SNS provider")
  @ApiResponses(
      value = {
        @ApiResponse(
            responseCode = "200",
            description = "Social login successful",
            content = @Content(schema = @Schema(implementation = LoginResponseDTO.class))),
      })
  @PostMapping("/social/login")
  @ApiOrder(value = 3)
  public ResponseEntity<BaseResponse<LoginResponseDTO>> loginWithSocial(
      @Valid @RequestBody LoginWithSocialRequestDTO request) {
    BaseResponse<LoginResponseDTO> response = authFacade.loginWithSocial(request);
    return ResponseEntity.ok(response);
  }

  /** Verify email address */
  @Operation(
      summary = "[GUEST] Verify Email",
      description =
          "Verify user email address. If phone is also verified, user will be auto-logged in.")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Email verified successfully"),
      })
  @RateLimit(value = RateLimit.Type.CUSTOM, capacity = 30, windowSeconds = 900)
  @PostMapping("/verify-email")
  @ApiOrder(value = 4)
  public ResponseEntity<BaseResponse<VerifyEmailResponseDTO>> verifyEmail(
      @Valid @RequestBody VerifyEmailRequestDTO request) {

    BaseResponse<VerifyEmailResponseDTO> response = authFacade.verifyEmail(request);
    return ResponseEntity.ok(response);
  }

  /** Verify email page */
  @RateLimit(value = RateLimit.Type.CUSTOM, capacity = 30, windowSeconds = 900)
  @GetMapping("/verify-email-page")
  @Hidden
  public ModelAndView verifyEmailPage(
      @RequestParam("email") String email, @RequestParam("token") String token) {

    VerifyEmailRequestDTO request = new VerifyEmailRequestDTO();
    request.setEmail(EmailUtils.normalize(email));
    request.setOtp(token);

    authFacade.verifyEmail(request);

    ModelAndView mav = new ModelAndView("email/register-email-verify");
    mav.addObject("redirectUrl", baseUrlProperties.getFrontend());
    mav.addObject("countdown", 3);

    return mav;
  }

  /// Resend email verification
  @RateLimit(value = RateLimit.Type.CUSTOM, capacity = 20, windowSeconds = 3600)
  @Operation(
      summary = "[GUEST] Resend Email Verification",
      description = "Resend email verification link")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "Verification email sent"),
      })
  @PostMapping("/resend-email-verification")
  @ApiOrder(value = 5)
  public ResponseEntity<BaseResponse<Void>> resendEmailVerification(
      @Valid @RequestBody ResendVerificationEmailRequestDTO request) {

    BaseResponse<Void> response = authFacade.resendVerificationEmail(request);
    return ResponseEntity.ok(response);
  }

  /// Send OTP via WhatsApp
  @RateLimit(RateLimit.Type.API)
  @Operation(summary = "[GUEST] Send OTP", description = "Send OTP to phone number via WhatsApp")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "OTP sent successfully"),
      })
  @PostMapping("/send-otp")
  @ApiOrder(value = 6)
  public ResponseEntity<BaseResponse<Void>> sendOTP(@Valid @RequestBody SendOTPRequestDTO request) {
    BaseResponse<Void> response = authFacade.sendOTP(request);
    return ResponseEntity.ok(response);
  }

  /// Verify OTP and login/register
  @Operation(summary = "[GUEST] Verify OTP", description = "Verify OTP and login/register")
  @ApiResponses(
      value = {
        @ApiResponse(responseCode = "200", description = "OTP verified, user logged in"),
      })
  @PostMapping("/verify-otp")
  @ApiOrder(value = 7)
  public ResponseEntity<BaseResponse<LoginResponseDTO>> verifyOTP(
      @Valid @RequestBody VerifyOTPRequestDTO request) {
    BaseResponse<LoginResponseDTO> response = authFacade.verifyOTP(request);
    return ResponseEntity.ok(response);
  }

  /** Initiate Google OAuth2 flow Use case: User clicks "Login with Google" button */
  @Hidden
  @Operation(summary = "⚠️ [TEST ONLY] [BROWSER ONLY] Google OAuth Redirect")
  @GetMapping("/google/{provider}/redirect")
  public ResponseEntity<Void> redirectToGoogle(@PathVariable String provider) {
    OAuthProviderHandler handler = handlers.get(provider + "OAuthHandler");
    String state = oauthStateService.generateState();

    return ResponseEntity.status(HttpStatus.FOUND)
        .location(URI.create(handler.buildAuthorizationUrl(state)))
        .build();
  }

  /** Google OAuth2 callback Use case: Google redirects back after user authorizes */
  @Hidden
  @RateLimit(RateLimit.Type.OAUTH_CALLBACK)
  @GetMapping("/callback/google")
  public ResponseEntity<Void> googleCallback(
      @RequestParam(value = "code", required = false) String code,
      @RequestParam(value = "state", required = false) String state,
      @RequestParam(value = "error", required = false) String error,
      HttpServletResponse httpServletResponse) {
    return handleOAuthCallback(
        SocialProvider.GOOGLE,
        code,
        state,
        error,
        authFacade::loginWithGoogleOAuth2,
        httpServletResponse);
  }

  /** Helper: Redirect to frontend error page */
  private ResponseEntity<Void> redirectToFrontendError(String reason) {
    String errorUrl =
        String.format(
            "%s/auth/error?reason=%s",
            baseUrlProperties.getBackend(), URLEncoder.encode(reason, StandardCharsets.UTF_8));

    return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(errorUrl)).build();
  }

  private ResponseEntity<Void> handleOAuthCallback(
      SocialProvider provider,
      String code,
      String state,
      String error,
      Function<String, BaseResponse<LoginResponseDTO>> loginFunction,
      HttpServletResponse response) {

    if (error != null) {
      return redirectToFrontendError(error);
    }
    if (!oauthStateService.verifyAndConsume(state)) {
      return redirectToFrontendError("INVALID_STATE");
    }
    if (code == null || code.isBlank()) {
      return redirectToFrontendError("NO_CODE");
    }
    try {
      BaseResponse<LoginResponseDTO> loginResp = loginFunction.apply(code);
      setCookies(response, loginResp.getData());
      return redirectToFrontendSuccess();
    } catch (BusinessException e) {
      return redirectToFrontendError(e.getErrorCode().getCode());
    } catch (Exception e) {
      return redirectToFrontendError("UNKNOWN_ERROR");
    }
  }

  private void setCookies(HttpServletResponse response, LoginResponseDTO loginData) {
    Cookie accessTokenCookie = new Cookie("access_token", loginData.getToken().getAccessToken());
    accessTokenCookie.setAttribute("SameSite", "Lax"); // Prevent CSRF attacks
    accessTokenCookie.setHttpOnly(true);
    accessTokenCookie.setPath("/");
    accessTokenCookie.setSecure(cookieProperties.isSecure());
    accessTokenCookie.setMaxAge((int) (jwtProperties.getExpirationMs() / 1000));
    response.addCookie(accessTokenCookie);

    Cookie refreshTokenCookie = new Cookie("refresh_token", loginData.getToken().getRefreshToken());
    refreshTokenCookie.setAttribute("SameSite", "Strict"); // Prevent CSRF attacks
    refreshTokenCookie.setHttpOnly(true);
    refreshTokenCookie.setSecure(cookieProperties.isSecure()); // Only set to true in production
    refreshTokenCookie.setPath("/api/v1/auth/refresh-token");
    refreshTokenCookie.setMaxAge((int) (jwtProperties.getRefreshExpirationMs() / 1000));
    response.addCookie(refreshTokenCookie);
  }

  private ResponseEntity<Void> redirectToFrontendSuccess() {
    String successUrl = baseUrlProperties.getFrontend() + "/auth/success";
    return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(successUrl)).build();
  }

  @Operation(summary = "[GUEST]_Refresh token", description = "Refresh token")
  @PostMapping("/refresh-token")
  @ApiOrder(value = 8)
  public ResponseEntity<BaseResponse<RefreshTokenResponseDTO>> refreshToken(
      @Valid @RequestBody RefreshTokenRequestDTO request) {

    return ResponseEntity.ok(authFacade.refreshToken(request));
  }

  @RateLimit(value = RateLimit.Type.CUSTOM, capacity = 20, windowSeconds = 3600)
  @PostMapping("/forgot-password")
  @Operation(summary = "Forgot password", description = "Send password reset code to email address")
  @ApiOrder(value = 9)
  public ResponseEntity<BaseResponse<ForgotPasswordResponseDTO>> forgotPasswordEmail(
      @Valid @RequestBody ForgotPasswordEmailRequestDTO request) {

    BaseResponse<ForgotPasswordResponseDTO> response = authFacade.sendResetCodeToEmail(request);

    return ResponseEntity.ok(response);
  }

  @RateLimit(value = RateLimit.Type.CUSTOM, capacity = 30, windowSeconds = 900)
  @PostMapping("/reset-password/verify")
  @Operation(
      summary = "Verify reset code",
      description = "Verify reset code/OTP and get temporary reset token")
  @ApiOrder(value = 10)
  public ResponseEntity<BaseResponse<VerifyCodeResetPasswordResponseDTO>> verifyResetCode(
      @Valid @RequestBody VerifyResetCodeRequestDTO request) {

    BaseResponse<VerifyCodeResetPasswordResponseDTO> response = authFacade.verifyResetCode(request);

    return ResponseEntity.ok(response);
  }

  @PostMapping("/reset-password")
  @Operation(summary = "Reset password", description = "Reset password with verified reset token")
  @ApiOrder(value = 11)
  public ResponseEntity<BaseResponse<ResetPasswordResponseDTO>> resetPassword(
      @Valid @RequestBody ResetPasswordRequestDTO request) {

    BaseResponse<ResetPasswordResponseDTO> response = authFacade.resetPassword(request);

    return ResponseEntity.ok(response);
  }

  @Operation(summary = "[AUTHORIZED_USER]_Logout", description = "Remove user device/session")
  @PutMapping("/logout")
  @ApiOrder(value = 12)
  public ResponseEntity<BaseResponse<Boolean>> logout() {

    return ResponseEntity.ok(authFacade.logout());
  }
}
