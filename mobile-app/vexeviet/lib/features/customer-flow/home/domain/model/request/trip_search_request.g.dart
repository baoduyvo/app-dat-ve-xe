// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'trip_search_request.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

TripSearchRequest _$TripSearchRequestFromJson(Map<String, dynamic> json) =>
    TripSearchRequest(
      fromProvince: json['fromProvince'] as String?,
      toProvince: json['toProvince'] as String?,
      fromDate: json['fromDate'] as String?,
      toDate: json['toDate'] as String?,
    );

Map<String, dynamic> _$TripSearchRequestToJson(TripSearchRequest instance) =>
    <String, dynamic>{
      'fromProvince': instance.fromProvince,
      'toProvince': instance.toProvince,
      'fromDate': instance.fromDate,
      'toDate': instance.toDate,
    };
