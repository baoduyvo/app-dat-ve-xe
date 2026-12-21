import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/common/models/websocket/seat_status_update_message.dart';

part 'seat_update_batch_message.g.dart';

@JsonSerializable()
class SeatUpdateBatchMessage extends Equatable {
  final int tripId;
  final List<SeatStatusUpdateMessage> seats;
  final String action;

  const SeatUpdateBatchMessage({
    required this.tripId,
    required this.seats,
    required this.action,
  });

  factory SeatUpdateBatchMessage.fromJson(Map<String, dynamic> json) =>
      _$SeatUpdateBatchMessageFromJson(json);

  Map<String, dynamic> toJson() => _$SeatUpdateBatchMessageToJson(this);

  static const empty = SeatUpdateBatchMessage(
    tripId: 0,
    seats: [],
    action: '',
  );

  @override
  List<Object?> get props => [tripId, seats, action];
}