import 'package:equatable/equatable.dart';

sealed class OperatorVehiclesEvent extends Equatable {
  const OperatorVehiclesEvent();

  @override
  List<Object?> get props => [];
}

class OperatorVehiclesFetched extends OperatorVehiclesEvent {
  const OperatorVehiclesFetched();
}

class OperatorVehicleDeleted extends OperatorVehiclesEvent {
  final int id;

  const OperatorVehicleDeleted(this.id);

  @override
  List<Object?> get props => [id];
}
