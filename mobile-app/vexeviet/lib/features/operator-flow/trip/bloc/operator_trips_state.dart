import 'package:equatable/equatable.dart';
import '../../models/operator_trip.dart';

enum OperatorTripsStatus { initial, loading, success, failure }

class OperatorTripsState extends Equatable {
  final OperatorTripsStatus status;
  final List<OperatorTrip> trips;
  final String? error;

  const OperatorTripsState({
    this.status = OperatorTripsStatus.initial,
    this.trips = const [],
    this.error,
  });

  OperatorTripsState copyWith({
    OperatorTripsStatus? status,
    List<OperatorTrip>? trips,
    String? error,
  }) {
    return OperatorTripsState(
      status: status ?? this.status,
      trips: trips ?? this.trips,
      error: error,
    );
  }

  @override
  List<Object?> get props => [status, trips, error];
}
