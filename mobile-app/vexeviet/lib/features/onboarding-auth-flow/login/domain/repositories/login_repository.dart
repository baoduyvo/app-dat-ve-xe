import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_social_request.dart';

abstract class LoginRepository {
  Future<LoginResponse> loginWithEmail(LoginRequest request);

  Future<LoginResponse> loginWithSocial(LoginSocialRequest request);
}
