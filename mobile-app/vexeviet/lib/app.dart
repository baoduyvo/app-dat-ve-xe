import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/blocs/auth/auth_bloc.dart';
import 'package:vexeviet/common/blocs/language/language_bloc.dart';
import 'package:vexeviet/common/config/app_theme.dart';
import 'package:vexeviet/common/config/routes_config.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:flutter_localizations/flutter_localizations.dart';
import 'package:vexeviet/common/deeplink/deep_link_handler.dart';
import 'package:vexeviet/common/di/injector.dart';
import 'package:vexeviet/common/blocs/hold-countdown/hold_countdown_bloc.dart';

class VeXeVietApp extends StatefulWidget {
  const VeXeVietApp({super.key});

  @override
  State<VeXeVietApp> createState() => _VeXeVietAppState();
}

class _VeXeVietAppState extends State<VeXeVietApp> {
  final _navKey = GlobalKey<NavigatorState>();
  final _deepLinkHandler = DeepLinkHandler();

  @override
  void initState() {
    super.initState();
    _deepLinkHandler.init(_navKey);
  }

  @override
  void dispose() {
    _deepLinkHandler.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return MultiBlocProvider(
      providers: [
        BlocProvider<LanguageBloc>(
          create: (__) =>
              getIt<LanguageBloc>()..add(const InitialLanguageEvent()),
        ),
        BlocProvider<AuthBloc>(
          create: (__) => getIt<AuthBloc>()..add(const FetchDataEvent()),
        ),
        BlocProvider<HoldCountdownBloc>(
          create: (__) => getIt<HoldCountdownBloc>(),
        ),
      ],
      child: BlocBuilder<AuthBloc, AuthState>(
        builder: (__, state) {
          return MaterialApp(
            navigatorKey: _navKey,
            title: 'VeXeViet',
            theme: AppTheme.lightTheme,
            themeMode: ThemeMode.system,
            darkTheme: AppTheme.darkTheme,
            initialRoute: AppRouter.splash,
            locale: context.locale,
            supportedLocales: context.supportedLocales,
            localizationsDelegates: context.localizationDelegates,
            onGenerateRoute: RoutesConfig.onGenerateRoute,
            debugShowCheckedModeBanner: false,
          );
        },
      ),
    );
  }
}
