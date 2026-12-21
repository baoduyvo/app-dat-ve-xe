package doan.cuoiky.nhom1.facade.auth;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.auth.*;
import doan.cuoiky.nhom1.dtos.request.auth.*;
import jakarta.validation.constraints.NotNull;

public interface AuthFacade {

  BaseResponse<RegisterResponseDTO> register(RegisterRequestDTO request);

  BaseResponse<VerifyEmailResponseDTO> verifyEmail(VerifyEmailRequestDTO request);

  BaseResponse<Void> resendVerificationEmail(ResendVerificationEmailRequestDTO request);

  BaseResponse<LoginResponseDTO> login(LoginRequestDTO request);

  BaseResponse<LoginResponseDTO> loginWithSocial(LoginWithSocialRequestDTO request);

  BaseResponse<LoginResponseDTO> loginWithGoogleOAuth2(String authorizationCode);

  BaseResponse<RefreshTokenResponseDTO> refreshToken(RefreshTokenRequestDTO request);

  BaseResponse<Boolean> logout();

  BaseResponse<Void> sendOTP(SendOTPRequestDTO request);

  BaseResponse<LoginResponseDTO> verifyOTP(VerifyOTPRequestDTO request);

  BaseResponse<ForgotPasswordResponseDTO> sendResetCodeToEmail(
      ForgotPasswordEmailRequestDTO request);

  BaseResponse<VerifyCodeResetPasswordResponseDTO> verifyResetCode(
      VerifyResetCodeRequestDTO request);

  BaseResponse<ResetPasswordResponseDTO> resetPassword(@NotNull ResetPasswordRequestDTO request);
}
