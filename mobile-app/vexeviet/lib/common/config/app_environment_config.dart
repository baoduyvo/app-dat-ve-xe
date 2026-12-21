import 'package:flutter/foundation.dart';

enum AppEnvironment { prod, staging }

class AppEnvironmentConfig {
  static final _currentEnvironment = AppEnvironment.staging;

  static EnvironmentInfo get currentConfig => _getConfig(_currentEnvironment);

  static EnvironmentInfo _getConfig(AppEnvironment environment) {
    switch (environment) {
      case AppEnvironment.prod:
        return _prodConfig;
      case AppEnvironment.staging:
        return _stagingConfig;
    }
  }

  static String get currentBaseUrl =>
      _getConfig(_currentEnvironment).currentBaseUrl;

  static const EnvironmentInfo _prodConfig = EnvironmentInfo(
    environment: AppEnvironment.prod,
    appName: 'VeXeViet',
    androidBundleId: 'com.example.vexeviet',
    iosBundleId: 'com.example.vexeviet',
    googleClientIdAndroid:
        '278267702118-s7s1q7mjl9123efvklfl3cbg4vma0kfb.apps.googleusercontent.com',
    googleClientIdIOS:
        '278267702118-87usbmei5p65iadjpb6isop80aa74q36.apps.googleusercontent.com',
    googleClientIdWeb:
        '278267702118-sdtirv17i2j22i607j7v1p8somj1192c.apps.googleusercontent.com',
  );

  static const EnvironmentInfo _stagingConfig = EnvironmentInfo(
    environment: AppEnvironment.staging,
    appName: 'VeXeViet Staging',
    androidBundleId: 'com.example.vexeviet',
    iosBundleId: 'com.example.vexeviet',
    googleClientIdAndroid:
        '278267702118-s7s1q7mjl9123efvklfl3cbg4vma0kfb.apps.googleusercontent.com',
    googleClientIdIOS:
        '278267702118-87usbmei5p65iadjpb6isop80aa74q36.apps.googleusercontent.com',
    googleClientIdWeb:
        '278267702118-sdtirv17i2j22i607j7v1p8somj1192c.apps.googleusercontent.com',
  );
}

class EnvironmentInfo {
  const EnvironmentInfo({
    required this.environment,
    required this.appName,
    required this.androidBundleId,
    required this.iosBundleId,
    required this.googleClientIdAndroid,
    required this.googleClientIdIOS,
    required this.googleClientIdWeb,
  });

  final AppEnvironment environment;
  final String appName;
  final String androidBundleId;
  final String iosBundleId;
  final String googleClientIdAndroid;
  final String googleClientIdIOS;
  final String googleClientIdWeb;

  String get currentBundleId {
    if (defaultTargetPlatform == TargetPlatform.android) {
      return androidBundleId;
    } else if (defaultTargetPlatform == TargetPlatform.iOS) {
      return iosBundleId;
    }
    return androidBundleId;
  }

  String get currentBaseUrl {
    if (environment == AppEnvironment.prod) {
      return "https://vexeviet-product-api.onrender.com";
    }
    if (defaultTargetPlatform == TargetPlatform.android) {
      // return "http://10.0.2.2:8888";
      return "http://192.168.211.53:8888"; // nha tro
    } else if (defaultTargetPlatform == TargetPlatform.iOS) {
      return "http://localhost:8888";
    }
    return "http://localhost:8888";
  }

  bool get isProduction => environment == AppEnvironment.prod;

  bool get isStaging => environment == AppEnvironment.staging;

  String get environmentName => environment.name;
}
