import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'login_request.g.dart';

@JsonSerializable()
class LoginRequest extends Equatable {
  final String email;
  final String password;

  const LoginRequest({required this.email, required this.password});

  factory LoginRequest.fromJson(Map<String, dynamic> json) =>
      _$LoginRequestFromJson(json);

  Map<String, dynamic> toJson() => _$LoginRequestToJson(this);

  LoginRequest copyWith({String? username, String? password}) {
    return LoginRequest(
      email: username ?? this.email,
      password: password ?? this.password,
    );
  }

  static const empty = LoginRequest(email: '', password: '');

  @override
  List<Object?> get props => [email, password];
}
