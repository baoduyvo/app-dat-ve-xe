// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'hold_seats_request.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

HoldSeatsRequest _$HoldSeatsRequestFromJson(Map<String, dynamic> json) =>
    HoldSeatsRequest(
      tripId: (json['tripId'] as num).toInt(),
      seatNumbers: (json['seatNumbers'] as List<dynamic>)
          .map((e) => e as String)
          .toList(),
    );

Map<String, dynamic> _$HoldSeatsRequestToJson(HoldSeatsRequest instance) =>
    <String, dynamic>{
      'tripId': instance.tripId,
      'seatNumbers': instance.seatNumbers,
    };
