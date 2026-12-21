import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'hold_seats_request.g.dart';

@JsonSerializable()
class HoldSeatsRequest extends Equatable {
  final int tripId;
  final List<String> seatNumbers;

  const HoldSeatsRequest({
    required this.tripId,
    required this.seatNumbers,
  });

  factory HoldSeatsRequest.fromJson(Map<String, dynamic> json) =>
      _$HoldSeatsRequestFromJson(json);

  Map<String, dynamic> toJson() => _$HoldSeatsRequestToJson(this);

  HoldSeatsRequest copyWith({
    int? tripId,
    List<String>? seatNumbers,
  }) {
    return HoldSeatsRequest(
      tripId: tripId ?? this.tripId,
      seatNumbers: seatNumbers ?? this.seatNumbers,
    );
  }

  static const empty = HoldSeatsRequest(
    tripId: 0,
    seatNumbers: [],
  );

  @override
  List<Object?> get props => [tripId, seatNumbers];
}
