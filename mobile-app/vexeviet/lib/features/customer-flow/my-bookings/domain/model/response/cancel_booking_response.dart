import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/booking_status.dart';

part 'cancel_booking_response.g.dart';

@JsonSerializable()
class CancelBookingResponse extends Equatable {
  final int bookingId;
  final double? refundAmount;
  final double? cancellationFee;
  final BookingStatus? status;

  const CancelBookingResponse({
    required this.bookingId,
    this.refundAmount,
    this.cancellationFee,
    required this.status,
  });

  factory CancelBookingResponse.fromJson(Map<String, dynamic> json) =>
      _$CancelBookingResponseFromJson(json);

  Map<String, dynamic> toJson() => _$CancelBookingResponseToJson(this);

  static const empty = CancelBookingResponse(
    bookingId: -1,
    refundAmount: null,
    cancellationFee: null,
    status: null,
  );

  @override
  List<Object?> get props => [bookingId, refundAmount, cancellationFee, status];
}