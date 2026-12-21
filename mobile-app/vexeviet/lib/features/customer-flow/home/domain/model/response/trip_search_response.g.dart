// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'trip_search_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

TripSearchResponse _$TripSearchResponseFromJson(Map<String, dynamic> json) =>
    TripSearchResponse(
      from: json['from'] as String?,
      to: json['to'] as String?,
      tripId: (json['tripId'] as num).toInt(),
      tripUuid: json['tripUuid'] as String,
      departureDate: json['departureDate'] as String,
      departureTime: json['departureTime'] as String,
      arrivalTime: json['arrivalTime'] as String,
      duration: json['duration'] as String,
      price: (json['price'] as num).toInt(),
      availableSeats: (json['availableSeats'] as num).toInt(),
      operatorsId: json['operatorsId'] as String,
      operatorsName: json['operatorsName'] as String?,
      operatorsLogoUrl: json['operatorsLogoUrl'] as String?,
      operatorsDescription: json['operatorsDescription'] as String?,
      vehicleType: json['vehicleType'] as String?,
    );

Map<String, dynamic> _$TripSearchResponseToJson(TripSearchResponse instance) =>
    <String, dynamic>{
      'from': instance.from,
      'to': instance.to,
      'tripId': instance.tripId,
      'tripUuid': instance.tripUuid,
      'departureDate': instance.departureDate,
      'departureTime': instance.departureTime,
      'arrivalTime': instance.arrivalTime,
      'duration': instance.duration,
      'price': instance.price,
      'availableSeats': instance.availableSeats,
      'operatorsId': instance.operatorsId,
      'operatorsName': instance.operatorsName,
      'operatorsLogoUrl': instance.operatorsLogoUrl,
      'operatorsDescription': instance.operatorsDescription,
      'vehicleType': instance.vehicleType,
    };
