// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'seat_status_update_message.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SeatStatusUpdateMessage _$SeatStatusUpdateMessageFromJson(
  Map<String, dynamic> json,
) => SeatStatusUpdateMessage(
  tripId: (json['tripId'] as num).toInt(),
  seatNumber: json['seatNumber'] as String,
  status: json['status'] as String,
  heldByEmail: json['heldByEmail'] as String?,
  heldUntil: json['heldUntil'] as String?,
  messageType: json['messageType'] as String,
);

Map<String, dynamic> _$SeatStatusUpdateMessageToJson(
  SeatStatusUpdateMessage instance,
) => <String, dynamic>{
  'tripId': instance.tripId,
  'seatNumber': instance.seatNumber,
  'status': instance.status,
  'heldByEmail': instance.heldByEmail,
  'heldUntil': instance.heldUntil,
  'messageType': instance.messageType,
};
