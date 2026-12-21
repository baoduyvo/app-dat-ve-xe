import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'resend_otp_request.g.dart';

@JsonSerializable()
class ResendOtpRequest extends Equatable {
  final String email;

  const ResendOtpRequest({
    required this.email,
  });

  factory ResendOtpRequest.fromJson(Map<String, dynamic> json) =>
      _$ResendOtpRequestFromJson(json);

  Map<String, dynamic> toJson() => _$ResendOtpRequestToJson(this);

  static const empty = ResendOtpRequest(email: '');

  @override
  List<Object?> get props => [email];
}