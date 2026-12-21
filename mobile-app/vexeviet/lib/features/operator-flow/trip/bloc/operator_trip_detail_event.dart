import 'package:equatable/equatable.dart';

import '../../models/request/operator_trip_payload.dart';

abstract class OperatorTripDetailEvent extends Equatable {
  const OperatorTripDetailEvent();

  @override
  List<Object?> get props => [];
}

class OperatorTripDetailFetched extends OperatorTripDetailEvent {
  final int id;

  const OperatorTripDetailFetched(this.id);

  @override
  List<Object?> get props => [id];
}

class OperatorTripUpdated extends OperatorTripDetailEvent {
  final int id;
  final OperatorTripPayload payload;

  const OperatorTripUpdated({
    required this.id,
    required this.payload,
  });

  @override
  List<Object?> get props => [id, payload];
}

class OperatorTripCreated extends OperatorTripDetailEvent {
  final OperatorTripPayload payload;

  const OperatorTripCreated(this.payload);

  @override
  List<Object?> get props => [payload];
}

class OperatorTripDeleted extends OperatorTripDetailEvent {
  final int id;
  const OperatorTripDeleted(this.id);

  @override
  List<Object?> get props => [id];
}

/// Clear one-shot UI flags (justSaved/justDeleted) after UI reacts.
class OperatorTripDetailFlagsCleared extends OperatorTripDetailEvent {
  const OperatorTripDetailFlagsCleared();

  @override
  List<Object?> get props => [];
}
