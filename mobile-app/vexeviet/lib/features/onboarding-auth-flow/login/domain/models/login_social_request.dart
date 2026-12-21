import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/common/enums/auth_social_provider.dart';

part 'login_social_request.g.dart';

@JsonSerializable()
class LoginSocialRequest extends Equatable {
  final String token;
  final AuthSocialProvider provider;

  const LoginSocialRequest({required this.token, required this.provider});

  factory LoginSocialRequest.fromJson(Map<String, dynamic> json) =>
      _$LoginSocialRequestFromJson(json);

  Map<String, dynamic> toJson() => _$LoginSocialRequestToJson(this);

  LoginSocialRequest copyWith({String? token, AuthSocialProvider? provider}) {
    return LoginSocialRequest(
      token: token ?? this.token,
      provider: provider ?? this.provider,
    );
  }

  static const empty = LoginSocialRequest(
    token: '',
    provider: AuthSocialProvider.google,
  );

  @override
  List<Object?> get props => [token, provider];
}
