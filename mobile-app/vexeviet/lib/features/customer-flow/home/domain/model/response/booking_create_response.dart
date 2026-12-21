import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'booking_create_response.g.dart';

@JsonSerializable()
class BookingCreateResponse extends Equatable {
  final String bookingCode;
  final int bookingId;
  final List<String> seatNumbers;
  final int subtotal;
  final int discount;
  final int total;
  final String expiresAt;

  const BookingCreateResponse({
    required this.bookingCode,
    required this.bookingId,
    required this.seatNumbers,
    required this.subtotal,
    required this.discount,
    required this.total,
    required this.expiresAt,
  });

  factory BookingCreateResponse.fromJson(Map<String, dynamic> json) =>
      _$BookingCreateResponseFromJson(json);

  Map<String, dynamic> toJson() => _$BookingCreateResponseToJson(this);

  BookingCreateResponse copyWith({
    String? bookingCode,
    int? bookingId,
    List<String>? seatNumbers,
    int? subtotal,
    int? discount,
    int? total,
    String? expiresAt,
  }) {
    return BookingCreateResponse(
      bookingCode: bookingCode ?? this.bookingCode,
      bookingId: bookingId ?? this.bookingId,
      seatNumbers: seatNumbers ?? this.seatNumbers,
      subtotal: subtotal ?? this.subtotal,
      discount: discount ?? this.discount,
      total: total ?? this.total,
      expiresAt: expiresAt ?? this.expiresAt,
    );
  }

  static const empty = BookingCreateResponse(
    bookingCode: '',
    bookingId: 0,
    seatNumbers: [],
    subtotal: 0,
    discount: 0,
    total: 0,
    expiresAt: '',
  );

  @override
  List<Object?> get props => [
        bookingCode,
        bookingId,
        seatNumbers,
        subtotal,
        discount,
        total,
        expiresAt,
      ];
}
