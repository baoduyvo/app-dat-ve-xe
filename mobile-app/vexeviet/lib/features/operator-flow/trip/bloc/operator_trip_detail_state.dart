import 'package:equatable/equatable.dart';

import '../../models/operator_trip_detail.dart';

enum OperatorTripDetailStatus { initial, loading, saving, success, failure }

class OperatorTripDetailState extends Equatable {
  final OperatorTripDetailStatus status;
  final OperatorTripDetail? detail;
  final String? error;

  /// dùng cho UI listener: save xong thì pop về + show snackbar
  final bool justSaved;
  final bool justDeleted;

  const OperatorTripDetailState({
    this.status = OperatorTripDetailStatus.initial,
    this.detail,
    this.error,
    this.justSaved = false,
    this.justDeleted = false,
  });

  OperatorTripDetailState copyWith({
    OperatorTripDetailStatus? status,
    OperatorTripDetail? detail,
    String? error,
    bool? justSaved,
    bool? justDeleted,
  }) {
    return OperatorTripDetailState(
      status: status ?? this.status,
      detail: detail ?? this.detail,
      error: error,
      justSaved: justSaved ?? this.justSaved,
      justDeleted: justDeleted ?? this.justDeleted,
    );
  }

  @override
  List<Object?> get props => [status, detail, error, justSaved];
}
