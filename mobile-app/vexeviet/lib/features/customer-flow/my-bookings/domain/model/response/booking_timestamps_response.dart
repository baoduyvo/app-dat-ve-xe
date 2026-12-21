import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'booking_timestamps_response.g.dart';

@JsonSerializable()
class BookingTimestampsResponse extends Equatable {
  final String? reservedAt;
  final String? confirmedAt;
  final String? cancelledAt;

  const BookingTimestampsResponse({
    this.reservedAt,
    this.confirmedAt,
    this.cancelledAt,
  });

  factory BookingTimestampsResponse.fromJson(Map<String, dynamic> json) =>
      _$BookingTimestampsResponseFromJson(json);

  Map<String, dynamic> toJson() => _$BookingTimestampsResponseToJson(this);

  static const empty = BookingTimestampsResponse(
    reservedAt: null,
    confirmedAt: null,
    cancelledAt: null,
  );

  @override
  List<Object?> get props => [reservedAt, confirmedAt, cancelledAt];
}