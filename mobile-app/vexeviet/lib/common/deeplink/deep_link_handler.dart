import 'dart:async';
import 'package:app_links/app_links.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/blocs/hold-countdown/hold_countdown_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';

class DeepLinkHandler {
  final AppLinks _appLinks = AppLinks();
  StreamSubscription<Uri>? _sub;

  void init(GlobalKey<NavigatorState> navKey) {
    _sub = _appLinks.uriLinkStream.listen((uri) {
      debugPrint('DeepLink: $uri');

      if (uri.host == 'payment' && uri.path == '/payment_detail') {
        final bookingId = int.parse(uri.queryParameters['bookingId']!);

        // Stop giữ ghế
        navKey.currentContext?.read<HoldCountdownBloc>().add(
          StopHoldCountdown(),
        );

        // Điều hướng
        navKey.currentState?.pushNamed(
          AppRouter.paymentDetail,
          arguments: bookingId,
        );
      }
    });
  }

  void dispose() {
    _sub?.cancel();
  }
}
