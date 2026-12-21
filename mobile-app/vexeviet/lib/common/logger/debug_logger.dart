import 'package:flutter/foundation.dart';
import 'i_logger.dart';

class DebugLogger implements ILogger {
  @override
  void debug(String message) => debugPrint('🟦 [DEBUG] $message');

  @override
  void info(String message) => debugPrint('🟩 [INFO]  $message');

  @override
  void warning(String message) => debugPrint('🟨 [WARN]  $message');

  @override
  void error(String message, [dynamic error, StackTrace? stackTrace]) {
    debugPrint('🟥 [ERROR] $message');
    if (error != null) debugPrint('  ❌ Error: $error');
    if (stackTrace != null) debugPrint('  📍 StackTrace: $stackTrace');
  }
}
