// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'search_location_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

SearchLocationResponse _$SearchLocationResponseFromJson(
  Map<String, dynamic> json,
) => SearchLocationResponse(
  id: (json['id'] as num).toInt(),
  locationName: json['locationName'] as String,
);

Map<String, dynamic> _$SearchLocationResponseToJson(
  SearchLocationResponse instance,
) => <String, dynamic>{
  'id': instance.id,
  'locationName': instance.locationName,
};
