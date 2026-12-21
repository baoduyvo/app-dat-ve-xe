// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'hold_seats_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

HoldSeatsResponse _$HoldSeatsResponseFromJson(Map<String, dynamic> json) =>
    HoldSeatsResponse(
      heldUntil: json['heldUntil'] as String,
      expiresInSeconds: (json['expiresInSeconds'] as num).toInt(),
      seats: (json['seats'] as List<dynamic>).map((e) => e as String).toList(),
    );

Map<String, dynamic> _$HoldSeatsResponseToJson(HoldSeatsResponse instance) =>
    <String, dynamic>{
      'heldUntil': instance.heldUntil,
      'expiresInSeconds': instance.expiresInSeconds,
      'seats': instance.seats,
    };
