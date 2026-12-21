import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'floor_response.dart';

part 'trip_seats_response.g.dart';

@JsonSerializable()
class TripSeatsResponse extends Equatable {
  final int tripId;
  final int floorCount;
  final List<FloorResponse> floors;

  const TripSeatsResponse({
    required this.tripId,
    required this.floorCount,
    required this.floors,
  });

  factory TripSeatsResponse.fromJson(Map<String, dynamic> json) =>
      _$TripSeatsResponseFromJson(json);

  Map<String, dynamic> toJson() => _$TripSeatsResponseToJson(this);

  TripSeatsResponse copyWith({
    int? tripId,
    int? floorCount,
    List<FloorResponse>? floors,
  }) {
    return TripSeatsResponse(
      tripId: tripId ?? this.tripId,
      floorCount: floorCount ?? this.floorCount,
      floors: floors ?? this.floors,
    );
  }

  static const empty = TripSeatsResponse(
    tripId: -1,
    floorCount: 0,
    floors: [],
  );

  @override
  List<Object?> get props => [tripId, floorCount, floors];
}
