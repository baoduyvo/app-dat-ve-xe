// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'popular_trip_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PopularTripResponse _$PopularTripResponseFromJson(Map<String, dynamic> json) =>
    PopularTripResponse(
      routeId: (json['routeId'] as num).toInt(),
      fromProvince: json['fromProvince'] as String,
      toProvince: json['toProvince'] as String,
      routeName: json['routeName'] as String,
      minPrice: (json['minPrice'] as num).toDouble(),
      maxPrice: (json['maxPrice'] as num).toDouble(),
      totalTrips: (json['totalTrips'] as num).toInt(),
      totalBookings: (json['totalBookings'] as num).toInt(),
      operatorLogoUrl: json['operatorLogoUrl'] as String?,
      operatorName: json['operatorName'] as String?,
    );

Map<String, dynamic> _$PopularTripResponseToJson(
  PopularTripResponse instance,
) => <String, dynamic>{
  'routeId': instance.routeId,
  'fromProvince': instance.fromProvince,
  'toProvince': instance.toProvince,
  'routeName': instance.routeName,
  'minPrice': instance.minPrice,
  'maxPrice': instance.maxPrice,
  'totalTrips': instance.totalTrips,
  'totalBookings': instance.totalBookings,
  'operatorLogoUrl': instance.operatorLogoUrl,
  'operatorName': instance.operatorName,
};
