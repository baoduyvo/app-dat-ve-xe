import 'package:vexeviet/common/logger/debug_logger.dart';
import 'package:vexeviet/common/logger/i_logger.dart';

class LoggerHelper {
  static ILogger _logger = DebugLogger();

  static void useLogger(ILogger logger) {
    _logger = logger;
  }

  static void debug(String message) => _logger.debug(message);

  static void info(String message) => _logger.info(message);

  static void warning(String message) => _logger.warning(message);

  static void error(String message, [dynamic error, StackTrace? stackTrace]) =>
      _logger.error(message, error, stackTrace);
}
