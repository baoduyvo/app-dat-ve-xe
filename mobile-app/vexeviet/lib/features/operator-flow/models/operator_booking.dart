import 'package:intl/intl.dart';

class OperatorBooking {
  final int? id;
  final String? bookingCode;

  final String? passengerName;
  final String? passengerPhone;
  final String? passengerEmail;

  final int? tripId;
  final String? routeName;
  final DateTime? departureTime;
  final DateTime? arrivalTime;

  final int? totalSeats;
  final String? seatNumbers; // "A1, A2"
  final num? totalPrice;

  final String? status;
  final String? paymentStatus;

  final String? pickupPointName;
  final String? dropoffPointName;

  final DateTime? reservedAt;
  final DateTime? confirmedAt;

  // keep raw for debug
  final Map<String, dynamic>? raw;

  const OperatorBooking({
    this.id,
    this.bookingCode,
    this.passengerName,
    this.passengerPhone,
    this.passengerEmail,
    this.tripId,
    this.routeName,
    this.departureTime,
    this.arrivalTime,
    this.totalSeats,
    this.seatNumbers,
    this.totalPrice,
    this.status,
    this.paymentStatus,
    this.pickupPointName,
    this.dropoffPointName,
    this.reservedAt,
    this.confirmedAt,
    this.raw,
  });

  static DateTime? _parseDate(dynamic v) {
    if (v == null) return null;
    if (v is DateTime) return v;
    try {
      return DateTime.parse(v.toString());
    } catch (_) {
      return null;
    }
  }

  static num? _parseNum(dynamic v) {
    if (v == null) return null;
    if (v is num) return v;
    return num.tryParse(v.toString());
  }

  factory OperatorBooking.fromJson(Map<String, dynamic> json) {
    return OperatorBooking(
      id: (json['id'] as num?)?.toInt(),
      bookingCode: json['bookingCode']?.toString(),
      passengerName: json['passengerName']?.toString(),
      passengerPhone: json['passengerPhone']?.toString(),
      passengerEmail: json['passengerEmail']?.toString(),
      tripId: (json['tripId'] as num?)?.toInt(),
      routeName: json['routeName']?.toString(),
      departureTime: _parseDate(json['departureTime']),
      arrivalTime: _parseDate(json['arrivalTime']),
      totalSeats: (json['totalSeats'] as num?)?.toInt(),
      seatNumbers: json['seatNumbers']?.toString(),
      totalPrice: _parseNum(json['totalPrice']),
      status: json['status']?.toString(),
      paymentStatus: json['paymentStatus']?.toString(),
      pickupPointName: json['pickupPointName']?.toString(),
      dropoffPointName: json['dropoffPointName']?.toString(),
      reservedAt: _parseDate(json['reservedAt']),
      confirmedAt: _parseDate(json['confirmedAt']),
      raw: json,
    );
  }

  String get departureText {
    final dt = departureTime?.toLocal();
    if (dt == null) return '---';
    return DateFormat('HH:mm - dd/MM/yyyy').format(dt);
  }
}
