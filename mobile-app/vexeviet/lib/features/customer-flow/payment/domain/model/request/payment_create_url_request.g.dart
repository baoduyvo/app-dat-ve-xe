// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'payment_create_url_request.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PaymentCreateUrlRequest _$PaymentCreateUrlRequestFromJson(
  Map<String, dynamic> json,
) => PaymentCreateUrlRequest(
  amount: (json['amount'] as num).toDouble(),
  bookingInfo: json['bookingInfo'] as String,
  bookingId: (json['bookingId'] as num).toInt(),
  paymentMethod: $enumDecode(_$PaymentMethodEnumMap, json['paymentMethod']),
);

Map<String, dynamic> _$PaymentCreateUrlRequestToJson(
  PaymentCreateUrlRequest instance,
) => <String, dynamic>{
  'amount': instance.amount,
  'bookingInfo': instance.bookingInfo,
  'bookingId': instance.bookingId,
  'paymentMethod': _$PaymentMethodEnumMap[instance.paymentMethod]!,
};

const _$PaymentMethodEnumMap = {
  PaymentMethod.vnPay: 'VN_PAY',
  PaymentMethod.paypal: 'PAYPAL',
};
