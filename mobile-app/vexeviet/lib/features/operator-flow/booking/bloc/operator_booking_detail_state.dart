import 'package:equatable/equatable.dart';

import '../../models/operator_booking_detail.dart';

enum OperatorBookingDetailStatus { initial, loading, success, failure }

class OperatorBookingDetailState extends Equatable {
  final OperatorBookingDetailStatus status;
  final OperatorBookingDetail? detail;
  final String? error;

  const OperatorBookingDetailState({
    this.status = OperatorBookingDetailStatus.initial,
    this.detail,
    this.error,
  });

  OperatorBookingDetailState copyWith({
    OperatorBookingDetailStatus? status,
    OperatorBookingDetail? detail,
    String? error,
  }) {
    return OperatorBookingDetailState(
      status: status ?? this.status,
      detail: detail ?? this.detail,
      error: error,
    );
  }

  @override
  List<Object?> get props => [status, detail, error];
}
