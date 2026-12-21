import 'dart:async';

import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/app.dart';
import 'package:vexeviet/common/config/app_config.dart';
import 'package:vexeviet/common/di/injector.dart';
import 'package:vexeviet/common/services/local_storage_service.dart';
import 'package:vexeviet/simple_bloc_observer.dart';

void main() {
  runZonedGuarded(
    () async {
      WidgetsFlutterBinding.ensureInitialized();
      await EasyLocalization.ensureInitialized();

      configureDependencies();
      await AppConfig.init();
      await LocalStorageService.init();
      Bloc.observer = SimpleBlocObserver();

      runApp(
        EasyLocalization(
          supportedLocales: const [Locale('en'), Locale('vi'), Locale('hi')],
          path: 'assets/translations',
          fallbackLocale: const Locale('en'),
          startLocale: getCurrentLocale(),
          child: const VeXeVietApp(),
        ),
      );
    },
    (error, stack) {
      debugPrint('error in main = $error');
    },
  );
}

Locale getCurrentLocale() {
  final languageCode = LocalStorageService.getString('language_code');
  if (languageCode.isEmpty) {
    final localeDevice = WidgetsBinding.instance.platformDispatcher.locale;
    return Locale(localeDevice.languageCode);
  }
  return Locale(languageCode);
}
