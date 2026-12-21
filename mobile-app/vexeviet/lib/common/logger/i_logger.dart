abstract class ILogger {
  void debug(String message);

  void info(String message);

  void warning(String message);
  
  void error(String message, [dynamic error, StackTrace? stackTrace]);
}