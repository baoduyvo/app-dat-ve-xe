// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'trip_seats_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

TripSeatsResponse _$TripSeatsResponseFromJson(Map<String, dynamic> json) =>
    TripSeatsResponse(
      tripId: (json['tripId'] as num).toInt(),
      floorCount: (json['floorCount'] as num).toInt(),
      floors: (json['floors'] as List<dynamic>)
          .map((e) => FloorResponse.fromJson(e as Map<String, dynamic>))
          .toList(),
    );

Map<String, dynamic> _$TripSeatsResponseToJson(TripSeatsResponse instance) =>
    <String, dynamic>{
      'tripId': instance.tripId,
      'floorCount': instance.floorCount,
      'floors': instance.floors,
    };
