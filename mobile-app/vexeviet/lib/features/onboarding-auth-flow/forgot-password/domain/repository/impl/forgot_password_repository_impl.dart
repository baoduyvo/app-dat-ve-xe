import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/forgot_password_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/verify_reset_code_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/reset_password_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/response/forgot_password_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/response/verify_reset_code_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/response/reset_password_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/repository/forgot_password_repository.dart';

@Injectable(as: ForgotPasswordRepository)
class ForgotPasswordRepositoryImpl extends ForgotPasswordRepository {
  final BaseApiClient apiClient;

  ForgotPasswordRepositoryImpl({required this.apiClient});

  @override
  Future<ForgotPasswordResponse> forgotPassword(
    ForgotPasswordRequest request,
  ) async {
    try {
      final response = await apiClient.post(
        AppEndpoint.forgotPassword,
        data: request.toJson(),
      );

      LoggerHelper.info('Forgot password response: ${response.data}');
      return ForgotPasswordResponse.fromJson(response.data['data']);
    } catch (e) {
      LoggerHelper.error('Failed to send forgot password: $e');
      throw Exception(e);
    }
  }

  @override
  Future<VerifyResetCodeResponse> verifyResetCode(
    VerifyResetCodeRequest request,
  ) async {
    try {
      final response = await apiClient.post(
        AppEndpoint.verifyResetPassword,
        data: request.toJson(),
      );

      LoggerHelper.info('Verify reset code response: ${response.data}');
      return VerifyResetCodeResponse.fromJson(response.data['data']);
    } catch (e) {
      LoggerHelper.error('Failed to verify reset code: $e');
      throw Exception(e);
    }
  }

  @override
  Future<ResetPasswordResponse> resetPassword(
    ResetPasswordRequest request,
  ) async {
    try {
      final response = await apiClient.post(
        AppEndpoint.resetPassword,
        data: request.toJson(),
      );

      LoggerHelper.info('Reset password response: ${response.data}');
      return ResetPasswordResponse.fromJson(response.data['data']);
    } catch (e) {
      LoggerHelper.error('Failed to reset password: $e');
      throw Exception(e);
    }
  }
}