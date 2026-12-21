import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/register_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/resend_otp_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/verify_email_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/response/register_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/response/resend_otp_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/response/verify_email_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/repositories/register_repository.dart';

@Injectable(as: RegisterRepository)
class RegisterRepositoryImpl implements RegisterRepository {
  final BaseApiClient apiClient;

  RegisterRepositoryImpl({required this.apiClient});

  @override
  Future<RegisterResponse> register(RegisterRequest request) async {
    try {
      final response = await apiClient.post(
        AppEndpoint.register,
        data: request.toJson(),
      );

      return RegisterResponse.fromJson(response.data['data']);
    } catch (e) {
      throw Exception('Failed to register: $e');
    }
  }

  @override
  Future<VerifyEmailResponse> verifyEmail(VerifyEmailRequest request) async {
    try {
      final response = await apiClient.post(
        AppEndpoint.verifyEmail,
        data: request.toJson(),
      );

      LoggerHelper.info('Verify email response: ${response.data}');
      return VerifyEmailResponse.fromJson(response.data['data']);
    } catch (e) {
      LoggerHelper.error('Failed to verify email: $e');
      throw Exception(e);
    }
  }

  @override
  Future<ResendOtpResponse> resendOtp(ResendOtpRequest request) async {
    try {
      final response = await apiClient.post(
        AppEndpoint.resendVerifyEmail,
        data: request.toJson(),
      );

      LoggerHelper.info('Resend OTP response: ${response.data}');
      
      return ResendOtpResponse(
        message: 'Resend OTP successfully',
        success: true,
      );
    } catch (e) {
      LoggerHelper.error('Failed to resend OTP: $e');
      throw Exception(e);
    }
  }
}
