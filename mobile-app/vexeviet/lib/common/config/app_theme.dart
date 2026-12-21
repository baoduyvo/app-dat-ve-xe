import 'package:flutter/material.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class AppTheme {
  static final ThemeData darkTheme = ThemeData(
    brightness: Brightness.dark,
    colorScheme: ColorScheme.dark(
      primary: AppColor.primary,
      onPrimary: Colors.white,
      surface: const Color(0xFF1E1E1E),
      onSurface: AppColor.darkText,
    ),
    useMaterial3: true,
  );

  static final ThemeData lightTheme = ThemeData(
    brightness: Brightness.light,
    colorScheme: ColorScheme.light(
      primary: AppColor.primary,
      onPrimary: Colors.white,
      surface: Colors.white,
      onSurface: AppColor.darkText,
    ),
    useMaterial3: true,
  );
}
