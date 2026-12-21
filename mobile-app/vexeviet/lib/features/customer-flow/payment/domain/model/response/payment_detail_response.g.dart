// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'payment_detail_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PaymentDetailResponse _$PaymentDetailResponseFromJson(
  Map<String, dynamic> json,
) => PaymentDetailResponse(
  bookingId: (json['bookingId'] as num).toInt(),
  bookingCode: json['bookingCode'] as String,
  amount: (json['amount'] as num).toInt(),
  status: $enumDecode(_$PaymentStatusEnumMap, json['status']),
  paymentMethod: $enumDecode(_$PaymentMethodEnumMap, json['paymentMethod']),
  transactionId: json['transactionId'] as String,
  providerTransactionId: json['providerTransactionId'] as String,
  paidAt: json['paidAt'] == null
      ? null
      : DateTime.parse(json['paidAt'] as String),
  refundedAt: json['refundedAt'] == null
      ? null
      : DateTime.parse(json['refundedAt'] as String),
);

Map<String, dynamic> _$PaymentDetailResponseToJson(
  PaymentDetailResponse instance,
) => <String, dynamic>{
  'bookingId': instance.bookingId,
  'bookingCode': instance.bookingCode,
  'amount': instance.amount,
  'status': _$PaymentStatusEnumMap[instance.status]!,
  'paymentMethod': _$PaymentMethodEnumMap[instance.paymentMethod]!,
  'transactionId': instance.transactionId,
  'providerTransactionId': instance.providerTransactionId,
  'paidAt': instance.paidAt?.toIso8601String(),
  'refundedAt': instance.refundedAt?.toIso8601String(),
};

const _$PaymentStatusEnumMap = {
  PaymentStatus.pending: 'PENDING',
  PaymentStatus.success: 'SUCCESS',
  PaymentStatus.refunded: 'REFUNDED',
  PaymentStatus.failed: 'FAILED',
  PaymentStatus.invalid: 'INVALID',
};

const _$PaymentMethodEnumMap = {
  PaymentMethod.vnPay: 'VN_PAY',
  PaymentMethod.paypal: 'PAYPAL',
};
