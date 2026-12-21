import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'hold_seats_response.g.dart';

@JsonSerializable()
class HoldSeatsResponse extends Equatable {
  final String heldUntil;
  final int expiresInSeconds;
  final List<String> seats;

  const HoldSeatsResponse({
    required this.heldUntil,
    required this.expiresInSeconds,
    required this.seats,
  });

  factory HoldSeatsResponse.fromJson(Map<String, dynamic> json) =>
      _$HoldSeatsResponseFromJson(json);

  Map<String, dynamic> toJson() => _$HoldSeatsResponseToJson(this);

  HoldSeatsResponse copyWith({
    String? heldUntil,
    int? expiresInSeconds,
    List<String>? seats,
  }) {
    return HoldSeatsResponse(
      heldUntil: heldUntil ?? this.heldUntil,
      expiresInSeconds: expiresInSeconds ?? this.expiresInSeconds,
      seats: seats ?? this.seats,
    );
  }

  static const empty = HoldSeatsResponse(
    heldUntil: '',
    expiresInSeconds: 0,
    seats: [],
  );

  @override
  List<Object?> get props => [heldUntil, expiresInSeconds, seats];
}
