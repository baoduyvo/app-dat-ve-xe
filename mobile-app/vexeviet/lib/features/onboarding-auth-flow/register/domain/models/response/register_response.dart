import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'register_response.g.dart';

@JsonSerializable()
class RegisterResponse extends Equatable {
  final String uuid;
  final String fullName;
  final String email;
  final String phoneNumber;
  final bool emailVerified;

  const RegisterResponse({
    required this.uuid,
    required this.fullName,
    required this.email,
    required this.phoneNumber,
    required this.emailVerified,
  });

  factory RegisterResponse.fromJson(Map<String, dynamic> json) =>
      _$RegisterResponseFromJson(json);

  Map<String, dynamic> toJson() => _$RegisterResponseToJson(this);

  RegisterResponse copyWith({
    String? uuid,
    String? fullName,
    String? email,
    String? phoneNumber,
    bool? emailVerified,
  }) {
    return RegisterResponse(
      uuid: uuid ?? this.uuid,
      fullName: fullName ?? this.fullName,
      email: email ?? this.email,
      phoneNumber: phoneNumber ?? this.phoneNumber,
      emailVerified: emailVerified ?? this.emailVerified,
    );
  }

  static const empty = RegisterResponse(
    uuid: '',
    fullName: '',
    email: '',
    phoneNumber: '',
    emailVerified: false,
  );

  @override
  List<Object?> get props => [
        uuid,
        fullName,
        email,
        phoneNumber,
        emailVerified,
      ];
}
