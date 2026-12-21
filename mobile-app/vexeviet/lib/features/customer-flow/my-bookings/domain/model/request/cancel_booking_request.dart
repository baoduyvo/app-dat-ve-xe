import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'cancel_booking_request.g.dart';

@JsonSerializable()
class CancelBookingRequest extends Equatable {
  final String? reason;
  final String? description;

  const CancelBookingRequest({
    this.reason,
    this.description,
  });

  factory CancelBookingRequest.fromJson(Map<String, dynamic> json) =>
      _$CancelBookingRequestFromJson(json);

  Map<String, dynamic> toJson() => _$CancelBookingRequestToJson(this);

  @override
  List<Object?> get props => [reason, description];
}