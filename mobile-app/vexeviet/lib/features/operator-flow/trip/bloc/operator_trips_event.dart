import 'package:equatable/equatable.dart';

abstract class OperatorTripsEvent extends Equatable {
  const OperatorTripsEvent();
  @override
  List<Object?> get props => [];
}

class OperatorTripsFetched extends OperatorTripsEvent {
  const OperatorTripsFetched();
}

class OperatorTripDeletedRequested extends OperatorTripsEvent {
  final int id;
  const OperatorTripDeletedRequested(this.id);

  @override
  List<Object?> get props => [id];
}
