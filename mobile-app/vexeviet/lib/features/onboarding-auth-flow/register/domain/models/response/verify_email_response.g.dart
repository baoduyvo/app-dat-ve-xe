// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'verify_email_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

VerifyEmailResponse _$VerifyEmailResponseFromJson(Map<String, dynamic> json) =>
    VerifyEmailResponse(
      emailVerified: json['emailVerified'] as bool,
      accessToken: json['accessToken'] as String,
      refreshToken: json['refreshToken'] as String,
    );

Map<String, dynamic> _$VerifyEmailResponseToJson(
  VerifyEmailResponse instance,
) => <String, dynamic>{
  'emailVerified': instance.emailVerified,
  'accessToken': instance.accessToken,
  'refreshToken': instance.refreshToken,
};
