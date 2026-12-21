import 'package:json_annotation/json_annotation.dart';

enum AuthSocialProvider {
  @JsonValue('GOOGLE')
  google,
  @JsonValue('FACEBOOK')
  facebook,
}

extension AuthSocialProviderExt on AuthSocialProvider {
  String label() {
    switch (this) {
      case AuthSocialProvider.google:
        return "Google";
      case AuthSocialProvider.facebook:
        return "Facebook";
    }
  }
}
