import 'package:equatable/equatable.dart';
import '../../models/operator_route.dart';

enum OperatorRoutesStatus { initial, loading, success, failure }

class OperatorRoutesState extends Equatable {
  final OperatorRoutesStatus status;
  final List<OperatorRoute> routes;
  final int page;
  final int totalPage;
  final String? error;

  const OperatorRoutesState({
    this.status = OperatorRoutesStatus.initial,
    this.routes = const [],
    this.page = 0,
    this.totalPage = 0,
    this.error,
  });

  OperatorRoutesState copyWith({
    OperatorRoutesStatus? status,
    List<OperatorRoute>? routes,
    int? page,
    int? totalPage,
    String? error,
  }) {
    return OperatorRoutesState(
      status: status ?? this.status,
      routes: routes ?? this.routes,
      page: page ?? this.page,
      totalPage: totalPage ?? this.totalPage,
      error: error,
    );
  }

  @override
  List<Object?> get props => [status, routes, page, totalPage, error];
}
