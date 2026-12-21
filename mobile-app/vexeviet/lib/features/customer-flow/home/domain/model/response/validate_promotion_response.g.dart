// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'validate_promotion_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

ValidatePromotionResponse _$ValidatePromotionResponseFromJson(
  Map<String, dynamic> json,
) => ValidatePromotionResponse(
  valid: json['valid'] as bool,
  code: json['code'] as String?,
  description: json['description'] as String?,
  discountAmount: (json['discountAmount'] as num?)?.toDouble(),
  finalAmount: (json['finalAmount'] as num?)?.toDouble(),
  message: json['message'] as String,
);

Map<String, dynamic> _$ValidatePromotionResponseToJson(
  ValidatePromotionResponse instance,
) => <String, dynamic>{
  'valid': instance.valid,
  'code': instance.code,
  'description': instance.description,
  'discountAmount': instance.discountAmount,
  'finalAmount': instance.finalAmount,
  'message': instance.message,
};
