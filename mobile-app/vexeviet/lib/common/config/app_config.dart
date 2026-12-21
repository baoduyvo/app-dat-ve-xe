import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:package_info_plus/package_info_plus.dart';
import 'package:device_info_plus/device_info_plus.dart';

enum Environment {
  dev,
  prod;
}

class AppConfig {
  static Environment? env;
  static PackageInfo? packageInfo;
  static BaseDeviceInfo? deviceInfo;

  static bool isFromApp = false;

  static Future<void> init() async {
    env = Environment.values.firstWhere(
      (element) => element.name == appFlavor,
      orElse: () => Environment.dev,
    );

    packageInfo = await PackageInfo.fromPlatform();
    final deviceInfoPlugin = DeviceInfoPlugin();
    try {
      if (Platform.isAndroid) {
        deviceInfo = await deviceInfoPlugin.androidInfo;
      } else if (Platform.isIOS) {
        deviceInfo = await deviceInfoPlugin.iosInfo;
      } else {
        deviceInfo = null;
      }
    } catch (e) {
      debugPrint('Error getting device info: $e');
      deviceInfo = await deviceInfoPlugin.androidInfo;
    }

    debugPrint(
        'Info: ${packageInfo?.appName} | ${packageInfo?.packageName} | $env');
  }
}
