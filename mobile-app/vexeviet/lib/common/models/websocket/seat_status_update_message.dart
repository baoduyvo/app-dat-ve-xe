import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/seat_instances_status.dart';

part 'seat_status_update_message.g.dart';

@JsonSerializable()
class SeatStatusUpdateMessage extends Equatable {
  final int tripId;
  final String seatNumber;
  final String status;
  final String? heldByEmail;
  final String? heldUntil;
  final String messageType;

  const SeatStatusUpdateMessage({
    required this.tripId,
    required this.seatNumber,
    required this.status,
    this.heldByEmail,
    this.heldUntil,
    required this.messageType,
  });

  factory SeatStatusUpdateMessage.fromJson(Map<String, dynamic> json) =>
      _$SeatStatusUpdateMessageFromJson(json);

  Map<String, dynamic> toJson() => _$SeatStatusUpdateMessageToJson(this);

  SeatInstancesStatus get seatStatus {
    switch (status.toUpperCase()) {
      case 'AVAILABLE':
        return SeatInstancesStatus.available;
      case 'HELD':
        return SeatInstancesStatus.held;
      case 'BOOKED':
        return SeatInstancesStatus.booked;
      case 'DISABLED':
        return SeatInstancesStatus.disabled;
      default:
        return SeatInstancesStatus.available;
    }
  }

  static const empty = SeatStatusUpdateMessage(
    tripId: 0,
    seatNumber: '',
    status: '',
    messageType: '',
  );

  @override
  List<Object?> get props => [
        tripId,
        seatNumber,
        status,
        heldByEmail,
        heldUntil,
        messageType,
      ];
}