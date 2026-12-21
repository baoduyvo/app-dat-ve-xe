import 'package:equatable/equatable.dart';

abstract class OperatorTripBookingsEvent extends Equatable {
  const OperatorTripBookingsEvent();

  @override
  List<Object?> get props => [];
}

class OperatorTripBookingsFetched extends OperatorTripBookingsEvent {
  final int tripId;
  const OperatorTripBookingsFetched(this.tripId);

  @override
  List<Object?> get props => [tripId];
}
