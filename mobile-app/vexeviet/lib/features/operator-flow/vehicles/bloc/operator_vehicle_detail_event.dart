import 'package:equatable/equatable.dart';

import '../../models/request/operator_vehicle_payload.dart';

sealed class OperatorVehicleDetailEvent extends Equatable {
  const OperatorVehicleDetailEvent();

  @override
  List<Object?> get props => [];
}

class OperatorVehicleDetailFetched extends OperatorVehicleDetailEvent {
  final int id;

  const OperatorVehicleDetailFetched(this.id);

  @override
  List<Object?> get props => [id];
}

class OperatorVehicleCreated extends OperatorVehicleDetailEvent {
  final OperatorVehiclePayload payload;

  const OperatorVehicleCreated(this.payload);

  @override
  List<Object?> get props => [payload];
}

class OperatorVehicleUpdated extends OperatorVehicleDetailEvent {
  final int id;
  final OperatorVehiclePayload payload;

  const OperatorVehicleUpdated({
    required this.id,
    required this.payload,
  });

  @override
  List<Object?> get props => [id, payload];
}

class OperatorVehicleDeleted extends OperatorVehicleDetailEvent {
  final int id;

  const OperatorVehicleDeleted(this.id);

  @override
  List<Object?> get props => [id];
}

class OperatorVehicleDetailFlagsCleared extends OperatorVehicleDetailEvent {
  const OperatorVehicleDetailFlagsCleared();
}
