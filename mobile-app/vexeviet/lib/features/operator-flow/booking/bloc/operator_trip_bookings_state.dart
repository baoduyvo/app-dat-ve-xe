import 'package:equatable/equatable.dart';

import '../../models/operator_booking.dart';

enum OperatorTripBookingsStatus { initial, loading, success, failure }

class OperatorTripBookingsState extends Equatable {
  final OperatorTripBookingsStatus status;
  final List<OperatorBooking> bookings;
  final String? error;

  const OperatorTripBookingsState({
    this.status = OperatorTripBookingsStatus.initial,
    this.bookings = const [],
    this.error,
  });

  OperatorTripBookingsState copyWith({
    OperatorTripBookingsStatus? status,
    List<OperatorBooking>? bookings,
    String? error,
  }) {
    return OperatorTripBookingsState(
      status: status ?? this.status,
      bookings: bookings ?? this.bookings,
      error: error,
    );
  }

  @override
  List<Object?> get props => [status, bookings, error];
}
