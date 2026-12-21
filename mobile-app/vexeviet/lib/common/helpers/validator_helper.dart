import 'package:vexeviet/common/constants/app_regex_pattern.dart';

class ValidatorHelper {
  static bool isEmailValid(String txt) {
    if (txt.isEmpty) return false;
    return AppRegexPattern.email.hasMatch(txt);
  }

  static bool isPasswordValid(String txt) {
    if (txt.isEmpty) return false;
    return AppRegexPattern.password.hasMatch(txt);
  }

  static bool isUrlValid(String txt) {
    if (txt.isEmpty) return false;
    return AppRegexPattern.url.hasMatch(txt);
  }

  static bool isPhoneNumberValid(String txt) {
    if (txt.isEmpty) return false;
    return AppRegexPattern.phone.hasMatch(txt);
  }
}
