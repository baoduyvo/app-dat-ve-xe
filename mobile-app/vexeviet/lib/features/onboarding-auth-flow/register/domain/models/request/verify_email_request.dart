import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'verify_email_request.g.dart';

@JsonSerializable()
class VerifyEmailRequest extends Equatable {
  final String otp;

  const VerifyEmailRequest({
    required this.otp,
  });

  factory VerifyEmailRequest.fromJson(Map<String, dynamic> json) =>
      _$VerifyEmailRequestFromJson(json);

  Map<String, dynamic> toJson() => _$VerifyEmailRequestToJson(this);

  static const empty = VerifyEmailRequest(otp: '');

  @override
  List<Object?> get props => [otp];
}