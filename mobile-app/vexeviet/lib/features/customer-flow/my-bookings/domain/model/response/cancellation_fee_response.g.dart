// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'cancellation_fee_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

CancellationFeeResponse _$CancellationFeeResponseFromJson(
  Map<String, dynamic> json,
) => CancellationFeeResponse(
  totalAmount: (json['totalAmount'] as num).toDouble(),
  cancellationFee: (json['cancellationFee'] as num).toDouble(),
  refundAmount: (json['refundAmount'] as num).toDouble(),
);

Map<String, dynamic> _$CancellationFeeResponseToJson(
  CancellationFeeResponse instance,
) => <String, dynamic>{
  'totalAmount': instance.totalAmount,
  'cancellationFee': instance.cancellationFee,
  'refundAmount': instance.refundAmount,
};
