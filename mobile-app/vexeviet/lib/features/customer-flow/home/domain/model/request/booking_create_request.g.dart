// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'booking_create_request.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

BookingCreateRequest _$BookingCreateRequestFromJson(
  Map<String, dynamic> json,
) => BookingCreateRequest(
  tripId: (json['tripId'] as num).toInt(),
  seatNumbers: (json['seatNumbers'] as List<dynamic>)
      .map((e) => e as String)
      .toList(),
  pickupPointId: (json['pickupPointId'] as num).toInt(),
  dropoffPointId: (json['dropoffPointId'] as num).toInt(),
  passengerName: json['passengerName'] as String,
  passengerPhone: json['passengerPhone'] as String,
  passengerEmail: json['passengerEmail'] as String,
  promotionCode: json['promotionCode'] as String?,
);

Map<String, dynamic> _$BookingCreateRequestToJson(
  BookingCreateRequest instance,
) => <String, dynamic>{
  'tripId': instance.tripId,
  'seatNumbers': instance.seatNumbers,
  'pickupPointId': instance.pickupPointId,
  'dropoffPointId': instance.dropoffPointId,
  'passengerName': instance.passengerName,
  'passengerPhone': instance.passengerPhone,
  'passengerEmail': instance.passengerEmail,
  'promotionCode': instance.promotionCode,
};
