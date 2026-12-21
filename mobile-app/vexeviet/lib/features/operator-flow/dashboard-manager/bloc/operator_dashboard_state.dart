import 'package:equatable/equatable.dart';
import '../../models/operator_dashboard_stats.dart';

enum OperatorDashboardStatus { initial, loading, success, failure }

class OperatorDashboardState extends Equatable {
  final OperatorDashboardStatus status;
  final OperatorDashboardStats? stats;
  final String? error;

  const OperatorDashboardState({
    this.status = OperatorDashboardStatus.initial,
    this.stats,
    this.error,
  });

  OperatorDashboardState copyWith({
    OperatorDashboardStatus? status,
    OperatorDashboardStats? stats,
    String? error,
  }) {
    return OperatorDashboardState(
      status: status ?? this.status,
      stats: stats ?? this.stats,
      error: error,
    );
  }

  @override
  List<Object?> get props => [status, stats, error];
}
