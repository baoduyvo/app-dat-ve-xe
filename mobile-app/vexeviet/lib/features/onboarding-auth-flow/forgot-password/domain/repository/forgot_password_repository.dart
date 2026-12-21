import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/forgot_password_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/reset_password_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/verify_reset_code_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/response/forgot_password_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/response/reset_password_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/response/verify_reset_code_response.dart';

abstract class ForgotPasswordRepository {
  Future<ForgotPasswordResponse> forgotPassword(ForgotPasswordRequest request);

  Future<VerifyResetCodeResponse> verifyResetCode(
    VerifyResetCodeRequest request,
  );

  Future<ResetPasswordResponse> resetPassword(ResetPasswordRequest request);
}
