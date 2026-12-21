class AppRegexPattern {
  // Giống backend: tối thiểu 8 ký tự, có chữ hoa, chữ thường và số
  static final password = RegExp(
    r'^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,}$',
  );
  static final email = RegExp(
    r"^[a-zA-Z0-9.a-zA-Z0-9.!#$%&'*+-/=?^_`{|}~]+@[a-zA-Z0-9]+\.[a-zA-Z]+",
  );

  static final url = RegExp(r'^(https?|ftp):\/\/[^\s/$.?#].[^\s]*$');

  static final phone = RegExp(r'^0\d{9}$');
}
