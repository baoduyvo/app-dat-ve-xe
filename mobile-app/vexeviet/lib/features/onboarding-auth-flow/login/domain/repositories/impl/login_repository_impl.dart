import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/storage/token_storage.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_social_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/repositories/login_repository.dart';

@Injectable(as: LoginRepository)
class LoginRepositoryImpl extends LoginRepository {
  final BaseApiClient baseApiClient;
  final TokenStorage tokenStorage;

  LoginRepositoryImpl({
    required this.baseApiClient,
    required this.tokenStorage,
  });

  @override
  Future<LoginResponse> loginWithEmail(LoginRequest request) async {
    try {
      final response = await baseApiClient.post(
        AppEndpoint.login,
        data: request.toJson(),
      );

      LoggerHelper.info('Login response: ${response.data}');

      final result = response.data['data'];
      final responseData = LoginResponse.fromJson(result);
      
      await tokenStorage.saveTokens(responseData.token);
      return responseData;
    } catch (e) {
      LoggerHelper.error('Failed to login: $e');
      throw Exception(e);
    }
  }

  @override
  Future<LoginResponse> loginWithSocial(LoginSocialRequest request) async {
    try {
      final response = await baseApiClient.post(
        AppEndpoint.socialLogin,
        data: request.toJson(),
      );

      LoggerHelper.info('Login response: ${response.data}');

      final result = response.data['data'];
      final responseData = LoginResponse.fromJson(result);
      
      await tokenStorage.saveTokens(responseData.token);
      return responseData;
    } catch (e) {
      LoggerHelper.error('Failed to login: $e');
      throw Exception(e);
    }
  }
}
