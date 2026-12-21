import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'seat_response.dart';

part 'floor_response.g.dart';

@JsonSerializable()
class FloorResponse extends Equatable {
  final int floorNumber;
  final List<SeatResponse> seats;

  const FloorResponse({
    required this.floorNumber,
    required this.seats,
  });

  factory FloorResponse.fromJson(Map<String, dynamic> json) =>
      _$FloorResponseFromJson(json);

  Map<String, dynamic> toJson() => _$FloorResponseToJson(this);

  FloorResponse copyWith({
    int? floorNumber,
    List<SeatResponse>? seats,
  }) {
    return FloorResponse(
      floorNumber: floorNumber ?? this.floorNumber,
      seats: seats ?? this.seats,
    );
  }

  static const empty = FloorResponse(
    floorNumber: 0,
    seats: [],
  );

  @override
  List<Object?> get props => [floorNumber, seats];
}
