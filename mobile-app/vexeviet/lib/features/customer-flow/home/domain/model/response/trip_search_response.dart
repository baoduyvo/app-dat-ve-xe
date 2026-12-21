import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'trip_search_response.g.dart';

@JsonSerializable()
class TripSearchResponse extends Equatable {
  final String? from;
  final String? to;

  final int tripId;
  final String tripUuid;

  final String departureDate;
  final String departureTime;
  final String arrivalTime;
  final String duration;

  final int price;
  final int availableSeats;

  final String operatorsId;
  final String? operatorsName;
  final String? operatorsLogoUrl;
  final String? operatorsDescription;

  final String? vehicleType;

  const TripSearchResponse({
     this.from,
     this.to,
    required this.tripId,
    required this.tripUuid,
    required this.departureDate,
    required this.departureTime,
    required this.arrivalTime,
    required this.duration,
    required this.price,
    required this.availableSeats,
    required this.operatorsId,
    this.operatorsName,
    this.operatorsLogoUrl,
    this.operatorsDescription,
     this.vehicleType,
  });

  factory TripSearchResponse.fromJson(Map<String, dynamic> json) =>
      _$TripSearchResponseFromJson(json);

  Map<String, dynamic> toJson() => _$TripSearchResponseToJson(this);

  TripSearchResponse copyWith({
    String? from,
    String? to,
    int? tripId,
    String? tripUuid,
    String? departureDate,
    String? departureTime,
    String? arrivalTime,
    String? duration,
    int? price,
    int? availableSeats,
    String? operatorsId,
    String? operatorsName,
    String? operatorsLogoUrl,
    String? operatorsDescription,
    String? vehicleType,
  }) {
    return TripSearchResponse(
      from: from ?? this.from,
      to: to ?? this.to,
      tripId: tripId ?? this.tripId,
      tripUuid: tripUuid ?? this.tripUuid,
      departureDate: departureDate ?? this.departureDate,
      departureTime: departureTime ?? this.departureTime,
      arrivalTime: arrivalTime ?? this.arrivalTime,
      duration: duration ?? this.duration,
      price: price ?? this.price,
      availableSeats: availableSeats ?? this.availableSeats,
      operatorsId: operatorsId ?? this.operatorsId,
      operatorsName: operatorsName ?? this.operatorsName,
      operatorsLogoUrl: operatorsLogoUrl ?? this.operatorsLogoUrl,
      operatorsDescription:
          operatorsDescription ?? this.operatorsDescription,
      vehicleType: vehicleType ?? this.vehicleType,
    );
  }

  static const TripSearchResponse empty = TripSearchResponse(
    from: null,
    to: null,
    tripId: -1,
    tripUuid: '',
    departureDate: '',
    departureTime: '',
    arrivalTime: '',
    duration: '',
    price: 0,
    availableSeats: 0,
    operatorsId: '',
    operatorsName: null,
    operatorsLogoUrl: null,
    operatorsDescription: null,
    vehicleType: null,
  );

  @override
  List<Object?> get props => [
        from,
        to,
        tripId,
        tripUuid,
        departureDate,
        departureTime,
        arrivalTime,
        duration,
        price,
        availableSeats,
        operatorsId,
        operatorsName,
        operatorsLogoUrl,
        operatorsDescription,
        vehicleType,
      ];
}
