import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';

@LazySingleton()
class BiometricSettingsStorage {
  final FlutterSecureStorage _storage;

  static const String _keyEnabled = 'biometric_enabled';
  static const String _keyLastUsed = 'biometric_last_used';
  static const String _keySetupDismissed = 'biometric_setup_dismissed';
  static const String _keyDismissedAt = 'biometric_dismissed_at';

  // Don't show setup prompt again if dismissed within 7 days
  static const Duration dismissDuration = Duration(days: 7);

  BiometricSettingsStorage({FlutterSecureStorage? storage})
      : _storage = storage ?? const FlutterSecureStorage();

  /// Check if biometric is enabled
  Future<bool> isEnabled() async {
    try {
      final value = await _storage.read(key: _keyEnabled);
      return value == 'true';
    } catch (e) {
      LoggerHelper.error('Failed to read biometric enabled status: $e');
      return false;
    }
  }

  /// Set biometric enabled status
  Future<void> setEnabled(bool enabled) async {
    try {
      await _storage.write(key: _keyEnabled, value: enabled.toString());
      LoggerHelper.info('Biometric enabled status set to: $enabled');
    } catch (e) {
      LoggerHelper.error('Failed to set biometric enabled status: $e');
      rethrow;
    }
  }

  /// Get last used timestamp
  Future<DateTime?> getLastUsed() async {
    try {
      final value = await _storage.read(key: _keyLastUsed);
      if (value == null) return null;
      return DateTime.parse(value);
    } catch (e) {
      LoggerHelper.error('Failed to read last used timestamp: $e');
      return null;
    }
  }

  /// Update last used timestamp
  Future<void> updateLastUsed() async {
    try {
      final now = DateTime.now().toIso8601String();
      await _storage.write(key: _keyLastUsed, value: now);
    } catch (e) {
      LoggerHelper.error('Failed to update last used timestamp: $e');
    }
  }

  /// Check if user has dismissed setup prompt
  Future<bool> hasUserDismissedSetup() async {
    try {
      final dismissed = await _storage.read(key: _keySetupDismissed);
      if (dismissed != 'true') return false;

      // Check if dismiss period has expired
      final dismissedAtStr = await _storage.read(key: _keyDismissedAt);
      if (dismissedAtStr == null) return false;

      final dismissedAt = DateTime.parse(dismissedAtStr);
      final now = DateTime.now();
      final elapsed = now.difference(dismissedAt);

      // If more than dismissDuration has passed, reset
      if (elapsed > dismissDuration) {
        await setSetupDismissed(false);
        return false;
      }

      return true;
    } catch (e) {
      LoggerHelper.error('Failed to check setup dismissed status: $e');
      return false;
    }
  }

  /// Set setup dismissed status
  Future<void> setSetupDismissed(bool dismissed) async {
    try {
      await _storage.write(key: _keySetupDismissed, value: dismissed.toString());
      
      if (dismissed) {
        final now = DateTime.now().toIso8601String();
        await _storage.write(key: _keyDismissedAt, value: now);
        LoggerHelper.info('Biometric setup dismissed');
      } else {
        await _storage.delete(key: _keyDismissedAt);
      }
    } catch (e) {
      LoggerHelper.error('Failed to set setup dismissed status: $e');
      rethrow;
    }
  }

  /// Clear all biometric settings
  Future<void> clearAll() async {
    try {
      await _storage.delete(key: _keyEnabled);
      await _storage.delete(key: _keyLastUsed);
      await _storage.delete(key: _keySetupDismissed);
      await _storage.delete(key: _keyDismissedAt);
      LoggerHelper.info('All biometric settings cleared');
    } catch (e) {
      LoggerHelper.error('Failed to clear biometric settings: $e');
      rethrow;
    }
  }
}