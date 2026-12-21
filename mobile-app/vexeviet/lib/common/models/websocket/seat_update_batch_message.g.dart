// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'seat_update_batch_message.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SeatUpdateBatchMessage _$SeatUpdateBatchMessageFromJson(
  Map<String, dynamic> json,
) => SeatUpdateBatchMessage(
  tripId: (json['tripId'] as num).toInt(),
  seats: (json['seats'] as List<dynamic>)
      .map((e) => SeatStatusUpdateMessage.fromJson(e as Map<String, dynamic>))
      .toList(),
  action: json['action'] as String,
);

Map<String, dynamic> _$SeatUpdateBatchMessageToJson(
  SeatUpdateBatchMessage instance,
) => <String, dynamic>{
  'tripId': instance.tripId,
  'seats': instance.seats,
  'action': instance.action,
};
