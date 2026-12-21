// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'verify_reset_code_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

VerifyResetCodeResponse _$VerifyResetCodeResponseFromJson(
  Map<String, dynamic> json,
) => VerifyResetCodeResponse(
  resetToken: json['resetToken'] as String,
  validForMinutes: (json['validForMinutes'] as num).toInt(),
);

Map<String, dynamic> _$VerifyResetCodeResponseToJson(
  VerifyResetCodeResponse instance,
) => <String, dynamic>{
  'resetToken': instance.resetToken,
  'validForMinutes': instance.validForMinutes,
};
