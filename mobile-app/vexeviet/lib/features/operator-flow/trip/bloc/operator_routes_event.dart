import 'package:equatable/equatable.dart';

abstract class OperatorRoutesEvent extends Equatable {
  const OperatorRoutesEvent();

  @override
  List<Object?> get props => [];
}

class OperatorRoutesFetched extends OperatorRoutesEvent {
  final int page;
  final int size;

  const OperatorRoutesFetched({this.page = 0, this.size = 10});

  @override
  List<Object?> get props => [page, size];
}
