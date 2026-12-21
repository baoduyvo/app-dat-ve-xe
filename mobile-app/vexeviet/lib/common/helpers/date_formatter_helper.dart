import 'package:intl/intl.dart';

class DateFormatterHelper {
  static String formatDateTime(DateTime dateTime) {
    final formatter = DateFormat('MMM dd, yyyy HH:mm', 'vi');
    return formatter.format(dateTime);
  }

  static String formatDate(DateTime dateTime) {
    final formatter = DateFormat('MMM dd, yyyy');
    return formatter.format(dateTime);
  }

  /// Parse ISO 8601 datetime string to DateTime
  /// Example: "2026-03-03T08:00:00Z" -> DateTime
  static DateTime? parseIsoDateTime(String? dateTimeString) {
    if (dateTimeString == null || dateTimeString.isEmpty) return null;

    try {
      return DateTime.parse(dateTimeString);
    } catch (e) {
      return null;
    }
  }

  static String formatIsoDateTime(String? dateTimeString) {
    final dateTime = parseIsoDateTime(dateTimeString);
    if (dateTime == null) return '';
    return formatDateTime(dateTime);
  }
}
