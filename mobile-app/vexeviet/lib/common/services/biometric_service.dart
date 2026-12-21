import 'package:injectable/injectable.dart';
import 'package:local_auth/local_auth.dart';
import 'package:flutter/services.dart';
import 'package:app_settings/app_settings.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/storage/authen_storage.dart';
import 'package:vexeviet/common/storage/biometric_settings_storage.dart';

enum BiometricAuthResult {
  success,
  failed,
  notSupported,
  notEnrolled,
  locked,
  cancelled,
  error,
}

@LazySingleton()
class BiometricService {
  final LocalAuthentication _localAuth;
  final AuthenStorage _authenStorage;
  final BiometricSettingsStorage _settingsStorage;

  int _failedAttempts = 0;
  DateTime? _lockedUntil;

  static const int maxAttempts = 3;
  static const Duration lockDuration = Duration(seconds: 30);

  BiometricService({
    LocalAuthentication? localAuth,
    required AuthenStorage authenStorage,
    required BiometricSettingsStorage settingsStorage,
  }) : _localAuth = localAuth ?? LocalAuthentication(),
       _authenStorage = authenStorage,
       _settingsStorage = settingsStorage;

  /// Check if device supports biometric authentication
  Future<bool> isDeviceSupported() async {
    try {
      final canCheckBiometrics = await _localAuth.canCheckBiometrics;
      final isDeviceSupported = await _localAuth.isDeviceSupported();
      return canCheckBiometrics || isDeviceSupported;
    } catch (e) {
      LoggerHelper.error('Error checking biometric support: $e');
      return false;
    }
  }

  /// Check if biometric is enrolled on device
  Future<bool> isBiometricEnrolled() async {
    try {
      if (!await isDeviceSupported()) return false;

      final availableBiometrics = await _localAuth.getAvailableBiometrics();
      return availableBiometrics.isNotEmpty;
    } catch (e) {
      LoggerHelper.error('Error checking biometric enrollment: $e');
      return false;
    }
  }

  /// Get available biometric types
  Future<List<BiometricType>> getAvailableBiometrics() async {
    try {
      return await _localAuth.getAvailableBiometrics();
    } catch (e) {
      LoggerHelper.error('Error getting available biometrics: $e');
      return [];
    }
  }

  /// Get biometric type display name
  String getBiometricDisplayName(List<BiometricType> types) {
    if (types.isEmpty) return 'Sinh trắc học';
    if (types.contains(BiometricType.face)) return 'Face ID';
    if (types.contains(BiometricType.fingerprint)) return 'Vân tay';
    if (types.contains(BiometricType.iris)) return 'Mống mắt';
    return 'Sinh trắc học';
  }

  /// Check if user is locked due to failed attempts
  bool _isLocked() {
    if (_lockedUntil == null) return false;
    if (DateTime.now().isAfter(_lockedUntil!)) {
      _lockedUntil = null;
      _failedAttempts = 0;
      return false;
    }
    return true;
  }

  /// Get remaining lock time in seconds
  int getRemainingLockTime() {
    if (_lockedUntil == null) return 0;
    final remaining = _lockedUntil!.difference(DateTime.now()).inSeconds;
    return remaining > 0 ? remaining : 0;
  }

  /// Authenticate with biometric
  Future<BiometricAuthResult> authenticate({String? reason}) async {
    try {
      // Check if locked
      if (_isLocked()) {
        LoggerHelper.warning('Biometric authentication locked');
        return BiometricAuthResult.locked;
      }

      // Check device support
      if (!await isDeviceSupported()) {
        LoggerHelper.warning('Device does not support biometric');
        return BiometricAuthResult.notSupported;
      }

      // Check enrollment
      if (!await isBiometricEnrolled()) {
        LoggerHelper.warning('Biometric not enrolled on device');
        return BiometricAuthResult.notEnrolled;
      }

      // Get biometric type for custom message
      final types = await getAvailableBiometrics();
      final displayName = getBiometricDisplayName(types);

      final localizedReason =
          reason ?? 'Xác thực $displayName để đăng nhập nhanh và bảo mật';

      // Perform authentication
      final didAuthenticate = await _localAuth.authenticate(
        localizedReason: localizedReason,
        options: const AuthenticationOptions(
          biometricOnly: true,
          stickyAuth: true,
          useErrorDialogs: true,
        ),
      );

      if (didAuthenticate) {
        _failedAttempts = 0;
        _lockedUntil = null;
        LoggerHelper.info('Biometric authentication successful');
        return BiometricAuthResult.success;
      } else {
        _handleFailedAttempt();
        return BiometricAuthResult.failed;
      }
    } on PlatformException catch (e) {
      LoggerHelper.error('Biometric platform error: ${e.code} - ${e.message}');

      switch (e.code) {
        case 'NotAvailable':
          return BiometricAuthResult.notSupported;
        case 'NotEnrolled':
          return BiometricAuthResult.notEnrolled;
        case 'LockedOut':
        case 'PermanentlyLockedOut':
          return BiometricAuthResult.locked;
        case 'PasscodeNotSet':
          return BiometricAuthResult.notEnrolled;
        default:
          if (e.message?.toLowerCase().contains('cancel') ?? false) {
            return BiometricAuthResult.cancelled;
          }
          return BiometricAuthResult.error;
      }
    } catch (e) {
      LoggerHelper.error('Biometric authentication error: $e');
      return BiometricAuthResult.error;
    }
  }

  /// Handle failed authentication attempt
  void _handleFailedAttempt() {
    _failedAttempts++;
    LoggerHelper.warning('Failed attempt $_failedAttempts/$maxAttempts');

    if (_failedAttempts >= maxAttempts) {
      _lockedUntil = DateTime.now().add(lockDuration);
      LoggerHelper.warning('Biometric locked until $_lockedUntil');
    }
  }

  /// Enable biometric login for user
  Future<bool> enableBiometricLogin({
    required String email,
    required String password,
  }) async {
    try {
      // Verify device support
      if (!await isDeviceSupported()) {
        LoggerHelper.warning('Cannot enable: device not supported');
        return false;
      }

      // Verify enrollment
      if (!await isBiometricEnrolled()) {
        LoggerHelper.warning('Cannot enable: biometric not enrolled');
        return false;
      }

      // Authenticate first
      final result = await authenticate(
        reason: 'Xác thực để kích hoạt đăng nhập bằng vân tay',
      );

      if (result != BiometricAuthResult.success) {
        LoggerHelper.warning('Cannot enable: authentication failed');
        return false;
      }

      // Save credentials securely
      await _authenStorage.saveCredentials(email, password);

      // Save settings
      await _settingsStorage.setEnabled(true);
      await _settingsStorage.updateLastUsed();

      LoggerHelper.info('Biometric login enabled for $email');
      return true;
    } catch (e) {
      LoggerHelper.error('Failed to enable biometric login: $e');
      return false;
    }
  }

  /// Disable biometric login
  Future<void> disableBiometricLogin() async {
    try {
      await _authenStorage.clearCredentials();
      await _settingsStorage.setEnabled(false);
      LoggerHelper.info('Biometric login disabled');
    } catch (e) {
      LoggerHelper.error('Failed to disable biometric login: $e');
      rethrow;
    }
  }

  /// Check if biometric login is enabled
  Future<bool> isBiometricLoginEnabled() async {
    try {
      final isEnabled = await _settingsStorage.isEnabled();
      if (!isEnabled) return false;

      // Verify credentials exist
      final credentials = await _authenStorage.getCredentials();
      LoggerHelper.info('[isBiometricLoginEnabled] credentials: $credentials');
      
      return credentials != null;
    } catch (e) {
      LoggerHelper.error('Error checking biometric login status: $e');
      return false;
    }
  }

  /// Check if should show biometric setup prompt
  Future<bool> shouldShowSetupPrompt() async {
    try {
      // Don't show if not supported
      if (!await isDeviceSupported()) return false;

      // Don't show if not enrolled
      if (!await isBiometricEnrolled()) return false;

      // Don't show if already enabled
      if (await isBiometricLoginEnabled()) return false;

      // Don't show if user dismissed recently
      if (await _settingsStorage.hasUserDismissedSetup()) return false;

      return true;
    } catch (e) {
      LoggerHelper.error('Error checking setup prompt: $e');
      return false;
    }
  }

  /// Mark setup prompt as dismissed
  Future<void> dismissSetupPrompt() async {
    await _settingsStorage.setSetupDismissed(true);
  }

  /// Open device biometric settings
  void openBiometricSettings() {
    AppSettings.openAppSettings(type: AppSettingsType.security);
  }

  /// Get user-friendly error message
  String getErrorMessage(BiometricAuthResult result) {
    switch (result) {
      case BiometricAuthResult.success:
        return 'Xác thực thành công';
      case BiometricAuthResult.failed:
        return 'Xác thực thất bại. Vui lòng thử lại';
      case BiometricAuthResult.notSupported:
        return 'Thiết bị không hỗ trợ xác thực sinh trắc học';
      case BiometricAuthResult.notEnrolled:
        return 'Bạn chưa thiết lập sinh trắc học trên thiết bị';
      case BiometricAuthResult.locked:
        final seconds = getRemainingLockTime();
        return 'Đã vượt quá số lần thử. Vui lòng thử lại sau $seconds giây';
      case BiometricAuthResult.cancelled:
        return 'Đã hủy xác thực';
      case BiometricAuthResult.error:
        return 'Có lỗi xảy ra. Vui lòng thử lại';
    }
  }

  /// Reset failed attempts (call after successful password login)
  void resetFailedAttempts() {
    _failedAttempts = 0;
    _lockedUntil = null;
  }

  /// Clean up biometric data on logout
  Future<void> clearBiometricData() async {
    await disableBiometricLogin();
    resetFailedAttempts();
  }

  Future<void> disableBiometric() async {
    await disableBiometricLogin();
    resetFailedAttempts();
  }
}
