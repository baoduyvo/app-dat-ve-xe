// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'seat_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SeatResponse _$SeatResponseFromJson(Map<String, dynamic> json) => SeatResponse(
  seatInstanceId: (json['seatInstanceId'] as num).toInt(),
  seatNumber: json['seatNumber'] as String,
  seatType: json['seatType'] as String,
  rowNumber: (json['rowNumber'] as num).toInt(),
  columnNumber: (json['columnNumber'] as num).toInt(),
  price: (json['price'] as num).toInt(),
  status: $enumDecode(_$SeatInstancesStatusEnumMap, json['status']),
  heldUntil: json['heldUntil'] as String?,
  heldByMe: json['heldByMe'] as bool,
);

Map<String, dynamic> _$SeatResponseToJson(SeatResponse instance) =>
    <String, dynamic>{
      'seatInstanceId': instance.seatInstanceId,
      'seatNumber': instance.seatNumber,
      'seatType': instance.seatType,
      'rowNumber': instance.rowNumber,
      'columnNumber': instance.columnNumber,
      'price': instance.price,
      'status': _$SeatInstancesStatusEnumMap[instance.status]!,
      'heldUntil': instance.heldUntil,
      'heldByMe': instance.heldByMe,
    };

const _$SeatInstancesStatusEnumMap = {
  SeatInstancesStatus.available: 'AVAILABLE',
  SeatInstancesStatus.held: 'HELD',
  SeatInstancesStatus.booked: 'BOOKED',
  SeatInstancesStatus.disabled: 'DISABLED',
};
