import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'forgot_password_response.g.dart';

@JsonSerializable()
class ForgotPasswordResponse extends Equatable {
  final int expiresInMinutes;

  const ForgotPasswordResponse({
    required this.expiresInMinutes,
  });

  factory ForgotPasswordResponse.fromJson(Map<String, dynamic> json) =>
      _$ForgotPasswordResponseFromJson(json);

  Map<String, dynamic> toJson() => _$ForgotPasswordResponseToJson(this);

  static const empty = ForgotPasswordResponse(expiresInMinutes: 0);

  @override
  List<Object?> get props => [expiresInMinutes];
}