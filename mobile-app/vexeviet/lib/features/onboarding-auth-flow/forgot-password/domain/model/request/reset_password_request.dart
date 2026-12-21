import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'reset_password_request.g.dart';

@JsonSerializable()
class ResetPasswordRequest extends Equatable {
  final String resetToken;
  final String newPassword;
  final String confirmNewPassword;

  const ResetPasswordRequest({
    required this.resetToken,
    required this.newPassword,
    required this.confirmNewPassword,
  });

  factory ResetPasswordRequest.fromJson(Map<String, dynamic> json) =>
      _$ResetPasswordRequestFromJson(json);

  Map<String, dynamic> toJson() => _$ResetPasswordRequestToJson(this);

  static const empty = ResetPasswordRequest(
    resetToken: '',
    newPassword: '',
    confirmNewPassword: '',
  );

  @override
  List<Object?> get props => [resetToken, newPassword, confirmNewPassword];
}