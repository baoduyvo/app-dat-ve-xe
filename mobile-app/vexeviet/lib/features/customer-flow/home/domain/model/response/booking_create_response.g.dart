// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'booking_create_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

BookingCreateResponse _$BookingCreateResponseFromJson(
  Map<String, dynamic> json,
) => BookingCreateResponse(
  bookingCode: json['bookingCode'] as String,
  bookingId: (json['bookingId'] as num).toInt(),
  seatNumbers: (json['seatNumbers'] as List<dynamic>)
      .map((e) => e as String)
      .toList(),
  subtotal: (json['subtotal'] as num).toInt(),
  discount: (json['discount'] as num).toInt(),
  total: (json['total'] as num).toInt(),
  expiresAt: json['expiresAt'] as String,
);

Map<String, dynamic> _$BookingCreateResponseToJson(
  BookingCreateResponse instance,
) => <String, dynamic>{
  'bookingCode': instance.bookingCode,
  'bookingId': instance.bookingId,
  'seatNumbers': instance.seatNumbers,
  'subtotal': instance.subtotal,
  'discount': instance.discount,
  'total': instance.total,
  'expiresAt': instance.expiresAt,
};
