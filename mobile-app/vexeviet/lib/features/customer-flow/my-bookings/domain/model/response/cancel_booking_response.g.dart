// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'cancel_booking_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

CancelBookingResponse _$CancelBookingResponseFromJson(
  Map<String, dynamic> json,
) => CancelBookingResponse(
  bookingId: (json['bookingId'] as num).toInt(),
  refundAmount: (json['refundAmount'] as num?)?.toDouble(),
  cancellationFee: (json['cancellationFee'] as num?)?.toDouble(),
  status: $enumDecodeNullable(_$BookingStatusEnumMap, json['status']),
);

Map<String, dynamic> _$CancelBookingResponseToJson(
  CancelBookingResponse instance,
) => <String, dynamic>{
  'bookingId': instance.bookingId,
  'refundAmount': instance.refundAmount,
  'cancellationFee': instance.cancellationFee,
  'status': _$BookingStatusEnumMap[instance.status],
};

const _$BookingStatusEnumMap = {
  BookingStatus.pending: 'PENDING',
  BookingStatus.confirmed: 'CONFIRMED',
  BookingStatus.completed: 'COMPLETED',
  BookingStatus.cancelled: 'CANCELLED',
};
