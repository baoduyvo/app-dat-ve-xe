// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'my_booking_filter_request.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

MyBookingFilterRequest _$MyBookingFilterRequestFromJson(
  Map<String, dynamic> json,
) => MyBookingFilterRequest(
  status: $enumDecodeNullable(_$BookingStatusEnumMap, json['status']),
  paymentStatus: json['paymentStatus'] as String?,
  fromDate: json['fromDate'] as String?,
  toDate: json['toDate'] as String?,
  fromProvince: json['fromProvince'] as String?,
  toProvince: json['toProvince'] as String?,
  operatorId: (json['operatorId'] as num?)?.toInt(),
  keyword: json['keyword'] as String?,
  minPrice: (json['minPrice'] as num?)?.toDouble(),
  maxPrice: (json['maxPrice'] as num?)?.toDouble(),
);

Map<String, dynamic> _$MyBookingFilterRequestToJson(
  MyBookingFilterRequest instance,
) => <String, dynamic>{
  'status': _$BookingStatusEnumMap[instance.status],
  'paymentStatus': instance.paymentStatus,
  'fromDate': instance.fromDate,
  'toDate': instance.toDate,
  'fromProvince': instance.fromProvince,
  'toProvince': instance.toProvince,
  'operatorId': instance.operatorId,
  'keyword': instance.keyword,
  'minPrice': instance.minPrice,
  'maxPrice': instance.maxPrice,
};

const _$BookingStatusEnumMap = {
  BookingStatus.pending: 'PENDING',
  BookingStatus.confirmed: 'CONFIRMED',
  BookingStatus.completed: 'COMPLETED',
  BookingStatus.cancelled: 'CANCELLED',
};
