import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/config/google_signin_config.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/common/models/shared/user_auth_response.dart';
import 'package:vexeviet/common/services/biometric_service.dart';
import 'package:vexeviet/common/storage/authen_storage.dart';
import 'package:vexeviet/common/storage/token_storage.dart';
import 'package:google_sign_in/google_sign_in.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';

@LazySingleton()
class AuthService {
  final BaseApiClient baseApiClient;
  final TokenStorage tokenStorage;
  final AuthenStorage authenStorage;
  final BiometricService biometricService;

  AuthService({
    required this.baseApiClient,
    required this.tokenStorage,
    required this.authenStorage,
    required this.biometricService,
  });

  /// Login with Google
  Future<String?> loginWithGoogle() async {
    final googleSignIn = GoogleSignInConfig.instance;
    await googleSignIn.signOut();

    final GoogleSignInAccount? account = await googleSignIn.signIn();
    if (account == null) return null;

    final GoogleSignInAuthentication auth = await account.authentication;
    return auth.idToken;
  }

  /// Restore user session from stored tokens
  Future<UserAuthResponse?> restoreSession() async {
    try {
      final tokens = await tokenStorage.getValidTokens();
      if (tokens == null) return null;

      final response = await baseApiClient.get(AppEndpoint.clientProfile);
      final userAuth = UserAuthResponse.fromJson(response.data['data']);

      return userAuth;
    } catch (_) {
      return null;
    }
  }

  /// Require biometric authentication before sensitive transactions
  Future<bool> requireBiometricBeforeTransaction({
    required bool isEnabledBiometric,
    required Future<bool> Function() callback,
  }) async {
    try {
      final deviceSupported = await biometricService.isDeviceSupported();
      if (!deviceSupported) {
        LoggerHelper.info("Device does not support biometric.");
        return false;
      }

      // User did not enable biometric in settings → ask them
      if (!isEnabledBiometric) {
        final accepted = await callback();

        if (!accepted) {
          biometricService.openBiometricSettings();
          return false;
        }
      }

      final result = await biometricService.authenticate(
        reason: 'Xác thực để tiếp tục giao dịch',
      );

      return result == BiometricAuthResult.success;
    } catch (e) {
      LoggerHelper.error("Biometric check failed: $e");
      return false;
    }
  }

  /// Full logout - clear all data including biometric
  Future<void> logout() async {
    try {
      await tokenStorage.clearAll();
      await authenStorage.clearAll();
      await biometricService.clearBiometricData();
      LoggerHelper.info('Full logout completed');
    } catch (e) {
      LoggerHelper.error('Failed to logout: $e');
      rethrow;
    }
  }

  /// Soft logout - keep biometric data for quick return
  Future<void> softLogout() async {
    try {
      await tokenStorage.deleteAccessTokenOnly();
      LoggerHelper.info('Soft logout - biometric still available');
    } catch (e) {
      LoggerHelper.error('Failed to soft logout: $e');
      rethrow;
    }
  }

  /// Check if user is logged in
  Future<bool> isLoggedIn() async {
    try {
      return await tokenStorage.isAccessTokenValid();
    } catch (e) {
      LoggerHelper.error('Failed to check login status: $e');
      return false;
    }
  }

  /// Check if biometric quick login is available
  Future<bool> isBiometricQuickLoginAvailable() async {
    return await biometricService.isBiometricLoginEnabled();
  }

  Future<bool> isBiometricSupported() async {
    return await biometricService.isDeviceSupported();
  }

  Future<void> disableBiometric() async {
    await biometricService.disableBiometric();
  }
}