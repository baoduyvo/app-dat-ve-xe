// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'floor_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

FloorResponse _$FloorResponseFromJson(Map<String, dynamic> json) =>
    FloorResponse(
      floorNumber: (json['floorNumber'] as num).toInt(),
      seats: (json['seats'] as List<dynamic>)
          .map((e) => SeatResponse.fromJson(e as Map<String, dynamic>))
          .toList(),
    );

Map<String, dynamic> _$FloorResponseToJson(FloorResponse instance) =>
    <String, dynamic>{
      'floorNumber': instance.floorNumber,
      'seats': instance.seats,
    };
