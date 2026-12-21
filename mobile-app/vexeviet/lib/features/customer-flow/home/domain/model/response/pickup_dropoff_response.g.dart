// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'pickup_dropoff_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PickupDropoffResponse _$PickupDropoffResponseFromJson(
  Map<String, dynamic> json,
) => PickupDropoffResponse(
  id: (json['id'] as num).toInt(),
  name: json['name'] as String,
  address: json['address'] as String,
  order: (json['order'] as num).toInt(),
);

Map<String, dynamic> _$PickupDropoffResponseToJson(
  PickupDropoffResponse instance,
) => <String, dynamic>{
  'id': instance.id,
  'name': instance.name,
  'address': instance.address,
  'order': instance.order,
};
