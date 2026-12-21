import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/config/api_enpoints.dart';
import 'package:vexeviet/common/base/api_base.dart';

@LazySingleton()
class AuthRepository {
  final _apiBase = ApiBase();
  final _storage = const FlutterSecureStorage();

  // Future<UserModel> register(UserModel user) async {
  //   try {
  //     final response = await _apiClient.post(
  //       ApiEndpoints.register,
  //       data: user.toJson(),
  //     );
  //     final userData = response['user'] as Map<String, dynamic>? ?? {};

  //     final token = response['token'] as String?;
  //     final refreshToken = response['refreshToken'] as String?;

  //     if (token != null && refreshToken != null) {
  //       await _storage.write(key: 'jwt_token', value: token);
  //       await _storage.write(key: 'refresh_token', value: refreshToken);
  //     }

  //     return UserModel.fromJson(userData);
  //   } catch (e) {
  //     rethrow;
  //   }
  // }

  // Future<UserModel> login(String email, String password) async {
  //   try {
  //     final response = await _apiClient.post(
  //       ApiEndpoints.login,
  //       data: {'email': email, 'password': password},
  //     );

  //     final userData = response['user'] as Map<String, dynamic>? ?? {};
  //     final token = response['token'] as String?;
  //     final refreshToken = response['refreshToken'] as String?;

  //     if (token != null && refreshToken != null) {
  //       await _storage.write(key: 'jwt_token', value: token);
  //       await _storage.write(key: 'refresh_token', value: refreshToken);
  //     }

  //     return UserModel.fromJson(userData);
  //   } catch (e) {
  //     rethrow;
  //   }
  // }

  Future<void> logout() async {
    await _storage.delete(key: 'jwt_token');
    await _storage.delete(key: 'refresh_token');
  }

  Future<String?> refreshToken() async {
    final refreshToken = await _storage.read(key: 'refresh_token');
    if (refreshToken == null) return null;

    try {
      final response = await _apiBase.post(
        ApiEndpoints.refreshToken,
        data: {'refreshToken': refreshToken},
      );
      final newToken = response.data['token'] as String?;
      final newRefreshToken = response.data['refreshToken'] as String?;

      if (newToken != null && newRefreshToken != null) {
        await _storage.write(key: 'jwt_token', value: newToken);
        await _storage.write(key: 'refresh_token', value: newRefreshToken);
        return newToken;
      }

      return null;
    } catch (e) {
      await logout();
      return null;
    }
  }
}
