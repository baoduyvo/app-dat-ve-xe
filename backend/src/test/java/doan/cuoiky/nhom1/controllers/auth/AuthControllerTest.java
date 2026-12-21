package doan.cuoiky.nhom1.controllers.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import doan.cuoiky.nhom1.configs.properties.BaseUrlProperties;
import doan.cuoiky.nhom1.configs.properties.CookieProperties;
import doan.cuoiky.nhom1.configs.properties.JwtProperties;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.auth.LoginResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.auth.ResetPasswordResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.auth.TokenResponseDTO;
import doan.cuoiky.nhom1.dtos.request.auth.RefreshTokenRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.ResetPasswordRequestDTO;
import doan.cuoiky.nhom1.dtos.request.auth.VerifyEmailRequestDTO;
import doan.cuoiky.nhom1.facade.auth.AuthFacade;
import doan.cuoiky.nhom1.services.auth.OAuthStateService;
import doan.cuoiky.nhom1.services.auth.RegistrationGuard;
import doan.cuoiky.nhom1.services.auth.oauth.OAuthProviderHandler;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.support.ControllerTestBase;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.test.web.servlet.ResultActions;

class AuthControllerTest extends ControllerTestBase {
  @Mock AuthFacade authFacade;
  @Mock RegistrationGuard registrationGuard;
  @Mock OAuthProviderHandler googleHandler;
  private final OAuthStateService stateService = new OAuthStateService();

  @Override
  protected Object controller() {
    JwtProperties jwt = new JwtProperties();
    jwt.setExpirationMs(60_000L);
    jwt.setRefreshExpirationMs(120_000L);
    BaseUrlProperties urls = new BaseUrlProperties();
    urls.setFrontend("http://front.test");
    urls.setBackend("http://back.test");
    return new AuthController(
        authFacade,
        registrationGuard,
        jwt,
        stateService,
        new CookieProperties(),
        urls,
        Map.of("googleOAuthHandler", googleHandler));
  }

  @Test
  void registerReturns201() throws Exception {
    when(authFacade.register(any())).thenReturn(ok());
    mvc.perform(
            json(
                post("/api/v1/auth/register"),
                """
                {"email":"a@test.vn","password":"Matkhau123","confirmPassword":"Matkhau123",
                 "fullName":"An","phoneNumber":"0900000001"}
                """))
        .andExpect(status().isCreated());
  }

  @Test
  void registerStopsWhenCaptchaIsRequired() throws Exception {
    doThrow(new BusinessException(AuthErrorCode.CAPTCHA_REQUIRED.get()))
        .when(registrationGuard)
        .check(any(), eq("tok"));
    mvc.perform(
            json(
                post("/api/v1/auth/register"),
                """
                {"email":"a@test.vn","password":"Matkhau123","confirmPassword":"Matkhau123",
                 "fullName":"An","phoneNumber":"0900000001","captchaToken":"tok"}
                """))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.errorCode").value("AUTH.040"));
    verifyNoInteractions(authFacade);
  }

  @Test
  void registerValidatesInput() throws Exception {
    mvc.perform(json(post("/api/v1/auth/register"), "{\"email\":\"sai\",\"password\":\"ngan\"}"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors").isNotEmpty());
    verifyNoInteractions(authFacade);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "login|{\"email\":\"a@test.vn\",\"password\":\"matkhau123\"}",
        "social/login|{\"token\":\"t\",\"provider\":\"GOOGLE\"}",
        "verify-email|{\"email\":\"a@test.vn\",\"otp\":\"123456\"}",
        "resend-email-verification|{\"email\":\"a@test.vn\"}",
        "send-otp|{\"phoneNumber\":\"0900000001\"}",
        "verify-otp|{\"phoneNumber\":\"0900000001\",\"otp\":\"123456\"}",
        "forgot-password|{\"email\":\"a@test.vn\"}",
        "reset-password/verify|{\"email\":\"a@test.vn\",\"code\":\"123456\"}"
      })
  void validRequestsReachTheFacade(String path, String body) throws Exception {
    mvc.perform(json(post("/api/v1/auth/" + path), body)).andExpect(status().isOk());
    assertThat(Mockito.mockingDetails(authFacade).getInvocations()).hasSize(1);
  }

  @Test
  void refreshTokenAcceptsJson() throws Exception {
    mvc.perform(json(post("/api/v1/auth/refresh-token"), "{\"refreshToken\":\"r\"}"))
        .andExpect(status().isOk());
    verify(authFacade).refreshToken(new RefreshTokenRequestDTO("r"));
  }

  @Test
  void refreshTokenDelegates() {
    var request = new RefreshTokenRequestDTO("r");
    ((AuthController) controller()).refreshToken(request);
    verify(authFacade).refreshToken(request);
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {"verify-email|{\"otp\":\"123456\"}", "reset-password/verify|{\"code\":\"123456\"}"})
  void codeWithoutEmailIsRejected(String path, String body) throws Exception {
    mvc.perform(json(post("/api/v1/auth/" + path), body))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value("email"));
    verifyNoInteractions(authFacade);
  }

  @Test
  void resetPasswordAcceptsJson() throws Exception {
    mvc.perform(
            json(
                post("/api/v1/auth/reset-password"),
                """
                {"resetToken":"t","newPassword":"Matkhaumoi1","confirmNewPassword":"Matkhaumoi1"}
                """))
        .andExpect(status().isOk());
    verify(authFacade).resetPassword(any());
  }

  @Test
  void resetPasswordDelegates() {
    var request = ResetPasswordRequestDTO.builder().resetToken("t").build();
    BaseResponse<ResetPasswordResponseDTO> response = ok();
    when(authFacade.resetPassword(request)).thenReturn(response);
    assertThat(((AuthController) controller()).resetPassword(request).getBody()).isSameAs(response);
  }

  @Test
  void logout() throws Exception {
    mvc.perform(put("/api/v1/auth/logout")).andExpect(status().isOk());
    verify(authFacade).logout();
  }

  @Test
  void verifyEmailPage() throws Exception {
    mvc.perform(
            get("/api/v1/auth/verify-email-page")
                .param("email", " A@test.vn")
                .param("token", "123456"))
        .andExpect(view().name("email/register-email-verify"))
        .andExpect(model().attribute("redirectUrl", "http://front.test"));
    verify(authFacade).verifyEmail(new VerifyEmailRequestDTO("a@test.vn", "123456"));
  }

  @Test
  void redirectsToGoogle() throws Exception {
    when(googleHandler.buildAuthorizationUrl(anyString())).thenReturn("https://google.test/auth");
    mvc.perform(get("/api/v1/auth/google/google/redirect"))
        .andExpect(status().isFound())
        .andExpect(redirectedUrl("https://google.test/auth"));
  }

  @Test
  void googleCallbackSetsCookies() throws Exception {
    var token = TokenResponseDTO.builder().accessToken("acc").refreshToken("ref").build();
    when(authFacade.loginWithGoogleOAuth2("code"))
        .thenReturn(BaseResponse.success(new LoginResponseDTO(token, null)));
    callback("code", stateService.generateState(), null)
        .andExpect(redirectedUrl("http://front.test/auth/success"))
        .andExpect(cookie().value("access_token", "acc"))
        .andExpect(cookie().httpOnly("access_token", true))
        .andExpect(cookie().maxAge("access_token", 60))
        .andExpect(cookie().value("refresh_token", "ref"))
        .andExpect(cookie().path("refresh_token", "/api/v1/auth/refresh-token"));
  }

  @Test
  void googleCallbackErrors() throws Exception {
    String error = "http://back.test/auth/error?reason=";
    callback(null, null, "access_denied").andExpect(redirectedUrl(error + "access_denied"));
    callback("code", "la", null).andExpect(redirectedUrl(error + "INVALID_STATE"));
    callback(null, stateService.generateState(), null).andExpect(redirectedUrl(error + "NO_CODE"));
    callback(" ", stateService.generateState(), null).andExpect(redirectedUrl(error + "NO_CODE"));
    when(authFacade.loginWithGoogleOAuth2("code"))
        .thenThrow(new BusinessException(AuthErrorCode.AUTH_INACTIVE_USER.get()))
        .thenThrow(new IllegalStateException());
    callback("code", stateService.generateState(), null)
        .andExpect(redirectedUrl(error + "AUTH.003"));
    callback("code", stateService.generateState(), null)
        .andExpect(redirectedUrl(error + "UNKNOWN_ERROR"));
  }

  private ResultActions callback(String code, String state, String error) throws Exception {
    var request = get("/api/v1/auth/callback/google");
    if (code != null) request.param("code", code);
    if (state != null) request.param("state", state);
    if (error != null) request.param("error", error);
    return mvc.perform(request).andExpect(status().isFound());
  }
}
