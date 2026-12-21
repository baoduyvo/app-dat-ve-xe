import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/booking_timestamps_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/location_info_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/passenger_info_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/ticket_item_response.dart';

part 'my_booking_response.g.dart';

@JsonSerializable()
class MyBookingResponse extends Equatable {
  final int bookingId;
  final String bookingCode;
  final String bookingStatus;
  final String paymentStatus;
  final String operatorName;
  final String? operatorLogoUrl;
  final String fromProvince;
  final String toProvince;
  final String departureTime;
  final String departureDate;
  final String departureDateTime;
  final LocationInfoResponse pickup;
  final LocationInfoResponse dropoff;
  final String seats;
  final int? totalSeats;
  final double totalPrice;
  final double subtotal;
  final double discountAmount;
  final List<TicketItemResponse> tickets;
  final PassengerInfoResponse passenger;
  final BookingTimestampsResponse timestamps;
  final String? notes;

  const MyBookingResponse({
    required this.bookingId,
    required this.bookingCode,
    required this.bookingStatus,
    required this.paymentStatus,
    required this.operatorName,
    this.operatorLogoUrl,
    required this.fromProvince,
    required this.toProvince,
    required this.departureTime,
    required this.departureDate,
    required this.departureDateTime,
    required this.pickup,
    required this.dropoff,
    required this.seats,
    this.totalSeats,
    required this.totalPrice,
    required this.subtotal,
    required this.discountAmount,
    required this.tickets,
    required this.passenger,
    required this.timestamps,
    this.notes,
  });

  factory MyBookingResponse.fromJson(Map<String, dynamic> json) =>
      _$MyBookingResponseFromJson(json);

  Map<String, dynamic> toJson() => _$MyBookingResponseToJson(this);

  static const empty = MyBookingResponse(
    bookingId: -1,
    bookingCode: '',
    bookingStatus: '',
    paymentStatus: '',
    operatorName: '',
    operatorLogoUrl: null,
    fromProvince: '',
    toProvince: '',
    departureTime: '',
    departureDate: '',
    departureDateTime: '',
    pickup: LocationInfoResponse.empty,
    dropoff: LocationInfoResponse.empty,
    seats: '',
    totalSeats: null,
    totalPrice: 0,
    subtotal: 0,
    discountAmount: 0,
    tickets: [],
    passenger: PassengerInfoResponse.empty,
    timestamps: BookingTimestampsResponse.empty,
    notes: null,
  );

  @override
  List<Object?> get props => [
    bookingId,
    bookingCode,
    bookingStatus,
    paymentStatus,
    operatorName,
    operatorLogoUrl,
    fromProvince,
    toProvince,
    departureTime,
    departureDate,
    departureDateTime,
    pickup,
    dropoff,
    seats,
    totalSeats,
    totalPrice,
    subtotal,
    discountAmount,
    tickets,
    passenger,
    timestamps,
    notes,
  ];
}
