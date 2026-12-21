import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';

@LazySingleton()
class AuthenStorage {
  final FlutterSecureStorage _storage;

  static const String _keyEmail = 'biometric_email';
  static const String _keyPassword = 'biometric_password';
  static const String _keyRole = 'user_role';
  static const String _keySavedAt = 'biometric_saved_at';

  AuthenStorage({FlutterSecureStorage? storage})
    : _storage = storage ?? const FlutterSecureStorage();

  // ==================== BIOMETRIC CREDENTIALS ====================

  /// Save login credentials for biometric authentication
  Future<void> saveCredentials(String email, String password) async {
    try {
      await _storage.write(key: _keyEmail, value: email);
      await _storage.write(key: _keyPassword, value: password);
      await _storage.write(
        key: _keySavedAt,
        value: DateTime.now().toIso8601String(),
      );
      LoggerHelper.info('Credentials saved for biometric login');
    } catch (e) {
      LoggerHelper.error('Failed to save credentials: $e');
      rethrow;
    }
  }

  /// Get saved credentials
  Future<BiometricCredentials?> getCredentials() async {
    try {
      final email = await _storage.read(key: _keyEmail);
      final password = await _storage.read(key: _keyPassword);
      final savedAtStr = await _storage.read(key: _keySavedAt);

      if (email == null || password == null) {
        LoggerHelper.info('No saved credentials found');
        return null;
      }

      final savedAt = savedAtStr != null
          ? DateTime.parse(savedAtStr)
          : DateTime.now();

      return BiometricCredentials(
        email: email,
        password: password,
        savedAt: savedAt,
      );
    } catch (e) {
      LoggerHelper.error('Failed to get credentials: $e');
      return null;
    }
  }

  /// Check if credentials exist
  Future<bool> hasCredentials() async {
    final credentials = await getCredentials();
    return credentials != null;
  }

  /// Clear saved credentials
  Future<void> clearCredentials() async {
    try {
      await _storage.delete(key: _keyEmail);
      await _storage.delete(key: _keyPassword);
      await _storage.delete(key: _keySavedAt);
      LoggerHelper.info('Biometric credentials cleared');
    } catch (e) {
      LoggerHelper.error('Failed to clear credentials: $e');
      rethrow;
    }
  }

  /// Update password (when user changes password)
  Future<void> updatePassword(String newPassword) async {
    try {
      final email = await _storage.read(key: _keyEmail);
      if (email == null) {
        LoggerHelper.warning('Cannot update password: no email found');
        return;
      }

      await saveCredentials(email, newPassword);
      LoggerHelper.info('Password updated for biometric login');
    } catch (e) {
      LoggerHelper.error('Failed to update password: $e');
      rethrow;
    }
  }

  // ==================== USER ROLE ====================

  /// Save user role
  Future<void> saveRole(String role) async {
    try {
      await _storage.write(key: _keyRole, value: role);
      LoggerHelper.info('User role saved: $role');
    } catch (e) {
      LoggerHelper.error('Failed to save role: $e');
      rethrow;
    }
  }

  /// Get user role
  Future<String?> getRole() async {
    try {
      return await _storage.read(key: _keyRole);
    } catch (e) {
      LoggerHelper.error('Failed to get role: $e');
      return null;
    }
  }

  /// Clear user role
  Future<void> clearRole() async {
    try {
      await _storage.delete(key: _keyRole);
      LoggerHelper.info('User role cleared');
    } catch (e) {
      LoggerHelper.error('Failed to clear role: $e');
      rethrow;
    }
  }

  // ==================== CLEANUP ====================

  /// Clear all stored data
  Future<void> clearAll() async {
    await clearCredentials();
    await clearRole();
  }
}

/// Model for biometric credentials
class BiometricCredentials {
  final String email;
  final String password;
  final DateTime savedAt;

  BiometricCredentials({
    required this.email,
    required this.password,
    required this.savedAt,
  });

  /// Check if credentials are still fresh (not too old)
  bool isFresh({Duration maxAge = const Duration(days: 30)}) {
    final now = DateTime.now();
    final age = now.difference(savedAt);
    return age <= maxAge;
  }

  @override
  String toString() => 'BiometricCredentials(email: $email, savedAt: $savedAt)';
}
