import 'package:equatable/equatable.dart';

import '../../models/operator_vehicle_detail.dart';

enum OperatorVehicleDetailStatus { initial, loading, saving, success, failure }

class OperatorVehicleDetailState extends Equatable {
  final OperatorVehicleDetailStatus status;
  final OperatorVehicleDetail? detail;
  final String? error;

  /// UI flag: after create/update/delete success, set true once
  final bool justSaved;

  const OperatorVehicleDetailState({
    this.status = OperatorVehicleDetailStatus.initial,
    this.detail,
    this.error,
    this.justSaved = false,
  });

  OperatorVehicleDetailState copyWith({
    OperatorVehicleDetailStatus? status,
    OperatorVehicleDetail? detail,
    String? error,
    bool? justSaved,
  }) {
    return OperatorVehicleDetailState(
      status: status ?? this.status,
      detail: detail ?? this.detail,
      error: error,
      justSaved: justSaved ?? this.justSaved,
    );
  }

  @override
  List<Object?> get props => [status, detail, error, justSaved];
}
