import 'package:equatable/equatable.dart';
import '../../models/operator_vehicle.dart';

enum OperatorVehiclesStatus { initial, loading, success, failure }

class OperatorVehiclesState extends Equatable {
  final OperatorVehiclesStatus status;
  final List<OperatorVehicle> vehicles;
  final String? error;

  const OperatorVehiclesState({
    this.status = OperatorVehiclesStatus.initial,
    this.vehicles = const [],
    this.error,
  });

  OperatorVehiclesState copyWith({
    OperatorVehiclesStatus? status,
    List<OperatorVehicle>? vehicles,
    String? error,
  }) {
    return OperatorVehiclesState(
      status: status ?? this.status,
      vehicles: vehicles ?? this.vehicles,
      error: error,
    );
  }

  @override
  List<Object?> get props => [status, vehicles, error];
}
