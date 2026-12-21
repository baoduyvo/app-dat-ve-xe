import 'dart:convert';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/constants/app_const.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/models/token/token_response.dart';

abstract class TokenStorage {
  Future<void> saveTokens(TokenResponse tokens);

  Future<TokenResponse?> getTokens();

  Future<void> deleteTokens();

  Future<void> clearAll();

  Future<bool> isAccessTokenValid();

  Future<bool> isRefreshTokenValid();

  Future<TokenResponse?> getValidTokens();

  Future<void> logTokenStatus();

  Future<void> deleteAccessTokenOnly();
}

@LazySingleton(as: TokenStorage)
class SecureTokenStorage implements TokenStorage {
  final FlutterSecureStorage _storage;

  SecureTokenStorage({FlutterSecureStorage? storage})
      : _storage = storage ?? const FlutterSecureStorage();

  @override
  Future<void> saveTokens(TokenResponse tokenResponse) async {
    try {
      final jsonString = jsonEncode(tokenResponse.toJson());
      await _storage.write(
        key: AppConst.appToken,
        value: jsonString,
      );
      await logTokenStatus();
    } catch (e, st) {
      LoggerHelper.error('Failed to store tokens securely: $e', e, st);
      rethrow;
    }
  }

  @override
  Future<TokenResponse?> getTokens() async {
    try {
      final jsonString = await _storage.read(key: AppConst.appToken);

      if (jsonString == null) {
        LoggerHelper.warning('No tokens found in storage');
        return null;
      }

      final Map<String, dynamic> json = jsonDecode(jsonString);

      final tokens = TokenResponse.fromJson(json);
      return tokens;
    } catch (e) {
      LoggerHelper.error('Failed to get tokens: $e');
      return null;
    }
  }

  @override
  Future<bool> isAccessTokenValid() async {
    final tokens = await getTokens();
    if (tokens == null || tokens.accessToken.isEmpty) return false;
    final isValid = tokens.isAccessTokenValid;
    if (!isValid) {
      LoggerHelper.warning('Access token expired or invalid.');
    }
    return isValid;
  }

  @override
  Future<bool> isRefreshTokenValid() async {
    final tokens = await getTokens();
    if (tokens == null || tokens.refreshToken.isEmpty) {
      LoggerHelper.warning('No tokens or empty refresh token');
      return false;
    }
    final isValid = tokens.isRefreshTokenValid;
    if (!isValid) {
      LoggerHelper.warning('Refresh token expired or invalid.');
    }
    return isValid;
  }

  @override
  Future<TokenResponse?> getValidTokens() async {
    final tokens = await getTokens();
    if (tokens == null) return null;
    if (tokens.isAccessTokenValid) {
      return tokens;
    }
    if (tokens.isRefreshTokenValid) {
      LoggerHelper.warning(
          'Access token expired but refresh token is valid. Consider refreshing.');
      return tokens;
    }
    return null;
  }

  @override
  Future<void> logTokenStatus() async {
    final tokens = await getTokens();
    if (tokens == null) {
      LoggerHelper.info('No tokens found in storage');
      return;
    }
    if (!tokens.isAccessTokenValid) {
      LoggerHelper.warning('Access token expired or invalid.');
    }
    if (!tokens.isRefreshTokenValid) {
      LoggerHelper.warning('Refresh token expired or invalid.');
    }
  }

  @override
  Future<void> deleteTokens() async {
    await _storage.delete(key: AppConst.appToken);
    LoggerHelper.info('Tokens deleted from storage');
  }

  @override
  Future<void> clearAll() async {
    await _storage.deleteAll();
    LoggerHelper.info('All secure storage cleared');
  }

  @override
  Future<void> deleteAccessTokenOnly() async {
    try {
      final jsonString = await _storage.read(key: AppConst.appToken);
      if (jsonString == null) return;

      final Map<String, dynamic> json = jsonDecode(jsonString);
      json.remove('accessToken');
      await _storage.write(key: AppConst.appToken, value: jsonEncode(json));
      LoggerHelper.info('Access token deleted');
    } catch (e) {
      LoggerHelper.error('Failed to delete access token: $e');
      rethrow;
    }
  }
}
