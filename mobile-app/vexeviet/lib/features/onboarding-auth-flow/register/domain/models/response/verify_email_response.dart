import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'verify_email_response.g.dart';

@JsonSerializable()
class VerifyEmailResponse extends Equatable {
  final bool emailVerified;
  final String accessToken;
  final String refreshToken;

  const VerifyEmailResponse({
    required this.emailVerified,
    required this.accessToken,
    required this.refreshToken,
  });

  factory VerifyEmailResponse.fromJson(Map<String, dynamic> json) =>
      _$VerifyEmailResponseFromJson(json);

  Map<String, dynamic> toJson() => _$VerifyEmailResponseToJson(this);

  static const empty = VerifyEmailResponse(
    emailVerified: false,
    accessToken: '',
    refreshToken: '',
  );

  @override
  List<Object?> get props => [emailVerified, accessToken, refreshToken];
}