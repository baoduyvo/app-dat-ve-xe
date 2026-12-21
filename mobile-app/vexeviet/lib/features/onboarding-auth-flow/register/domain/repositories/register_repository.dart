import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/register_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/resend_otp_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/verify_email_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/response/register_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/response/resend_otp_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/response/verify_email_response.dart';

abstract class RegisterRepository {
  Future<RegisterResponse> register(RegisterRequest request);

  Future<VerifyEmailResponse> verifyEmail(VerifyEmailRequest request);

  Future<ResendOtpResponse> resendOtp(ResendOtpRequest request);
}
