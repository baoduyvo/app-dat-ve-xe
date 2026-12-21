import 'dart:convert';

import 'package:vexeviet/common/logger/logger_helper.dart';

class JwtHelper {
  static Map<String, dynamic>? decodeToken(String token) {
    try {
      final parts = token.split('.');
      if (parts.length != 3) {
        return null;
      }

      final payload = parts[1];

      String paddedPayload = payload;

      while (paddedPayload.endsWith('=')) {
        paddedPayload = paddedPayload.substring(0, paddedPayload.length - 1);
      }
      final remainder = paddedPayload.length % 4;
      if (remainder > 0) {
        paddedPayload += '=' * (4 - remainder);
      }

      final decoded = base64Url.decode(paddedPayload);
      final payloadJson = jsonDecode(utf8.decode(decoded));

      return payloadJson as Map<String, dynamic>;
    } catch (e) {
      LoggerHelper.error('Failed to decode JWT token: $e');
      return null;
    }
  }

  static DateTime? extractExpirationFromToken(String token) {
    final payload = decodeToken(token);
    if (payload == null) return null;

    final exp = payload['exp'] as int?;
    if (exp == null) return null;

    return DateTime.fromMillisecondsSinceEpoch(exp * 1000, isUtc: true);
  }

  static bool isTokenExpired(String token) {
    final expiration = extractExpirationFromToken(token);
    if (expiration == null) return true;

    final now = DateTime.now().toUtc();
    // Consider token expired 5 minutes before actual expiration
    final earlyExpiration = expiration.subtract(const Duration(minutes: 5));
    return now.isAfter(earlyExpiration);
  }

  static int? getTimeUntilExpiration(String token) {
    final expiration = extractExpirationFromToken(token);
    if (expiration == null) return null;
    final now = DateTime.now().toUtc();
    // Return time until early expiration (5 minutes before actual expiration)
    final earlyExpiration = expiration.subtract(const Duration(minutes: 5));
    final difference = earlyExpiration.difference(now);

    return difference.inSeconds;
  }

  static int? extractExpirationEpoch(String token) {
    final payload = decodeToken(token);
    if (payload == null) return null;
    final exp = payload['exp'] as int?;
    return exp;
  }

  static int getTimeLeftInMinutes(String token) {
    final exp = extractExpirationEpoch(token);
    if (exp == null) return 0;
    final now = DateTime.now().toUtc().millisecondsSinceEpoch ~/ 1000;
    return ((exp - now) / 60).floor();
  }

  static String formatExpirationTime(DateTime expiration) {
    return expiration.toUtc().toIso8601String();
  }
}
