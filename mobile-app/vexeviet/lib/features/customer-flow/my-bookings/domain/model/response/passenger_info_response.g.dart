// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'passenger_info_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

PassengerInfoResponse _$PassengerInfoResponseFromJson(
  Map<String, dynamic> json,
) => PassengerInfoResponse(
  name: json['name'] as String,
  phone: json['phone'] as String,
  email: json['email'] as String,
);

Map<String, dynamic> _$PassengerInfoResponseToJson(
  PassengerInfoResponse instance,
) => <String, dynamic>{
  'name': instance.name,
  'phone': instance.phone,
  'email': instance.email,
};
