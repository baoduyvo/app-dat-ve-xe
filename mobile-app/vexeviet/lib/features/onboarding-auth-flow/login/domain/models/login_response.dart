import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/common/models/shared/user_auth_response.dart';
import 'package:vexeviet/common/models/token/token_response.dart';

part 'login_response.g.dart';

@JsonSerializable()
class LoginResponse extends Equatable {
  final TokenResponse token;
  final UserAuthResponse user;

  const LoginResponse({required this.token, required this.user});

  factory LoginResponse.fromJson(Map<String, dynamic> json) =>
      _$LoginResponseFromJson(json);

  Map<String, dynamic> toJson() => _$LoginResponseToJson(this);

  static const LoginResponse empty = LoginResponse(
    token: TokenResponse.empty,
    user: UserAuthResponse.empty,
  );

  @override
  List<Object?> get props => [token, user];
}
