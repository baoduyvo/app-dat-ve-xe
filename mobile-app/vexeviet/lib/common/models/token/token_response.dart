import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/common/helpers/jwt_helper.dart';

part 'token_response.g.dart';

@JsonSerializable()
class TokenResponse extends Equatable {
  final String accessToken;
  final String refreshToken;
  final String expires;

  const TokenResponse({
    required this.accessToken,
    required this.refreshToken,
    required this.expires,
  });

  factory TokenResponse.fromJson(Map<String, dynamic> json) =>
      _$TokenResponseFromJson(json);

  Map<String, dynamic> toJson() => _$TokenResponseToJson(this);

  static const empty = TokenResponse(
    accessToken: '',
    refreshToken: '',
    expires: '',
  );

  bool get isAccessTokenValid {
    if (accessToken.isEmpty) return false;
    return !JwtHelper.isTokenExpired(accessToken);
  }

  bool get isRefreshTokenValid {
    if (refreshToken.isEmpty) return false;
    return !JwtHelper.isTokenExpired(refreshToken);
  }

  int get timeUntilAccessTokenExpires {
    return JwtHelper.getTimeUntilExpiration(accessToken) ?? 0;
  }

  int get timeUntilRefreshTokenExpires {
    return JwtHelper.getTimeUntilExpiration(refreshToken) ?? 0;
  }

  TokenResponse copyWith({
    String? accessToken,
    String? refreshToken,
    String? expires,
  }) => TokenResponse(
    accessToken: accessToken ?? this.accessToken,
    refreshToken: refreshToken ?? this.refreshToken,
    expires: expires ?? this.expires,
  );

  @override
  bool? get stringify => true;

  @override
  List<Object?> get props => [accessToken, refreshToken, expires];
}
