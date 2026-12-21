// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'payment_create_url_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PaymentCreateUrlResponse _$PaymentCreateUrlResponseFromJson(
  Map<String, dynamic> json,
) => PaymentCreateUrlResponse(
  amount: (json['amount'] as num).toDouble(),
  bookingId: json['bookingId'] as String,
  bookingInfo: json['bookingInfo'] as String,
  url: json['url'] as String,
);

Map<String, dynamic> _$PaymentCreateUrlResponseToJson(
  PaymentCreateUrlResponse instance,
) => <String, dynamic>{
  'amount': instance.amount,
  'bookingId': instance.bookingId,
  'bookingInfo': instance.bookingInfo,
  'url': instance.url,
};
