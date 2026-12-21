import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'register_request.g.dart';

@JsonSerializable()
class RegisterRequest extends Equatable {
  final String email;
  final String password;
  final String confirmPassword;
  final String fullName;
  final String phoneNumber;

  const RegisterRequest({
    required this.email,
    required this.password,
    required this.confirmPassword,
    required this.fullName,
    required this.phoneNumber,
  });

  factory RegisterRequest.fromJson(Map<String, dynamic> json) =>
      _$RegisterRequestFromJson(json);

  Map<String, dynamic> toJson() => _$RegisterRequestToJson(this);

  static const empty = RegisterRequest(
    email: '',
    password: '',
    confirmPassword: '',
    fullName: '',
    phoneNumber: '',
  );

  @override
  List<Object?> get props => [
    email,
    password,
    confirmPassword,
    fullName,
    phoneNumber,
  ];
}
