// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'booking_timestamps_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

BookingTimestampsResponse _$BookingTimestampsResponseFromJson(
  Map<String, dynamic> json,
) => BookingTimestampsResponse(
  reservedAt: json['reservedAt'] as String?,
  confirmedAt: json['confirmedAt'] as String?,
  cancelledAt: json['cancelledAt'] as String?,
);

Map<String, dynamic> _$BookingTimestampsResponseToJson(
  BookingTimestampsResponse instance,
) => <String, dynamic>{
  'reservedAt': instance.reservedAt,
  'confirmedAt': instance.confirmedAt,
  'cancelledAt': instance.cancelledAt,
};
