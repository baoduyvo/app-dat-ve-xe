import 'dart:io';

import 'package:google_sign_in/google_sign_in.dart';
import 'package:vexeviet/common/config/app_environment_config.dart';

class GoogleSignInConfig {
  static GoogleSignIn? _googleSignIn;

  static GoogleSignIn get instance {
    _googleSignIn ??= _createGoogleSignIn();
    return _googleSignIn!;
  }

  static GoogleSignIn _createGoogleSignIn() {
    if (Platform.isAndroid) {
      return GoogleSignIn(
        scopes: ['email', 'profile'],
        clientId: AppEnvironmentConfig.currentConfig.googleClientIdAndroid,
        serverClientId: AppEnvironmentConfig.currentConfig.googleClientIdWeb,
      );
    }
    return GoogleSignIn(
      scopes: ['email', 'profile'],
      clientId: AppEnvironmentConfig.currentConfig.googleClientIdIOS,
      serverClientId: AppEnvironmentConfig.currentConfig.googleClientIdWeb,
    );
  }

  static void reset() {
    _googleSignIn?.signOut();
    _googleSignIn = null;
  }
}
