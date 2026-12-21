import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'verify_reset_code_response.g.dart';

@JsonSerializable()
class VerifyResetCodeResponse extends Equatable {
  final String resetToken;
  final int validForMinutes;

  const VerifyResetCodeResponse({
    required this.resetToken,
    required this.validForMinutes,
  });

  factory VerifyResetCodeResponse.fromJson(Map<String, dynamic> json) =>
      _$VerifyResetCodeResponseFromJson(json);

  Map<String, dynamic> toJson() => _$VerifyResetCodeResponseToJson(this);

  static const empty = VerifyResetCodeResponse(
    resetToken: '',
    validForMinutes: 0,
  );

  @override
  List<Object?> get props => [resetToken, validForMinutes];
}