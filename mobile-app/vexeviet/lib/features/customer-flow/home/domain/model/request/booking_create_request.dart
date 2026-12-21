import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'booking_create_request.g.dart';

@JsonSerializable()
class BookingCreateRequest extends Equatable {
  final int tripId;
  final List<String> seatNumbers;
  final int pickupPointId;
  final int dropoffPointId;
  final String passengerName;
  final String passengerPhone;
  final String passengerEmail;
  final String? promotionCode;

  const BookingCreateRequest({
    required this.tripId,
    required this.seatNumbers,
    required this.pickupPointId,
    required this.dropoffPointId,
    required this.passengerName,
    required this.passengerPhone,
    required this.passengerEmail,
     this.promotionCode,
  });

  factory BookingCreateRequest.fromJson(Map<String, dynamic> json) =>
      _$BookingCreateRequestFromJson(json);

  Map<String, dynamic> toJson() => _$BookingCreateRequestToJson(this);

  BookingCreateRequest copyWith({
    int? tripId,
    List<String>? seatNumbers,
    int? pickupPointId,
    int? dropoffPointId,
    String? passengerName,
    String? passengerPhone,
    String? passengerEmail,
    String? promotionCode,
  }) {
    return BookingCreateRequest(
      tripId: tripId ?? this.tripId,
      seatNumbers: seatNumbers ?? this.seatNumbers,
      pickupPointId: pickupPointId ?? this.pickupPointId,
      dropoffPointId: dropoffPointId ?? this.dropoffPointId,
      passengerName: passengerName ?? this.passengerName,
      passengerPhone: passengerPhone ?? this.passengerPhone,
      passengerEmail: passengerEmail ?? this.passengerEmail,
      promotionCode: promotionCode ?? this.promotionCode,
    );
  }

  static const empty = BookingCreateRequest(
    tripId: 0,
    seatNumbers: [],
    pickupPointId: 0,
    dropoffPointId: 0,
    passengerName: '',
    passengerPhone: '',
    passengerEmail: '',
    promotionCode: null,
  );

  @override
  List<Object?> get props => [
        tripId,
        seatNumbers,
        pickupPointId,
        dropoffPointId,
        passengerName,
        passengerPhone,
        passengerEmail,
        promotionCode,
      ];
}
