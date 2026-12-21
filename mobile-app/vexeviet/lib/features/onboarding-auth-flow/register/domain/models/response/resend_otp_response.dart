import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'resend_otp_response.g.dart';

@JsonSerializable()
class ResendOtpResponse extends Equatable {
  final String message;
  final bool success;

  const ResendOtpResponse({
    required this.message,
    required this.success,
  });

  factory ResendOtpResponse.fromJson(Map<String, dynamic> json) =>
      _$ResendOtpResponseFromJson(json);

  Map<String, dynamic> toJson() => _$ResendOtpResponseToJson(this);

  static const empty = ResendOtpResponse(
    message: '',
    success: false,
  );

  @override
  List<Object?> get props => [message, success];
}