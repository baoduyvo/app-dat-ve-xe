class AppRegexPattern {
  static final password = RegExp(
    r'^(?=.*?[A-Z])(?=.*?[a-z])(?=.*?[0-9])(?=.*?[!@#\$&*~`)\%\-(_+=;:,.<>/?"[{\]}\|^]).{8,}$',
  );
  static final email = RegExp(
    r"^[a-zA-Z0-9.a-zA-Z0-9.!#$%&'*+-/=?^_`{|}~]+@[a-zA-Z0-9]+\.[a-zA-Z]+",
  );

  static final url = RegExp(r'^(https?|ftp):\/\/[^\s/$.?#].[^\s]*$');

  static final phone = RegExp(r'^\d{10,15}$');
}
