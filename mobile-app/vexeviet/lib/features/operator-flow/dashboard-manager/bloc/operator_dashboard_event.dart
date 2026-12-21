import 'package:equatable/equatable.dart';

abstract class OperatorDashboardEvent extends Equatable {
  const OperatorDashboardEvent();
  @override
  List<Object?> get props => [];
}

class OperatorDashboardFetched extends OperatorDashboardEvent {
  const OperatorDashboardFetched();
}
