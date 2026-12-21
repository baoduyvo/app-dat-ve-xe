import 'package:equatable/equatable.dart';

abstract class OperatorBookingsEvent extends Equatable {
  const OperatorBookingsEvent();

  @override
  List<Object?> get props => [];
}

class OperatorBookingsFetched extends OperatorBookingsEvent {
  final bool refresh;
  const OperatorBookingsFetched({this.refresh = false});

  @override
  List<Object?> get props => [refresh];
}

class OperatorBookingsLoadMore extends OperatorBookingsEvent {
  const OperatorBookingsLoadMore();
}

class OperatorBookingsFilterChanged extends OperatorBookingsEvent {
  final String? status;
  final String? searchKeyword;
  final DateTime? fromDate;
  final DateTime? toDate;

  const OperatorBookingsFilterChanged({
    this.status,
    this.searchKeyword,
    this.fromDate,
    this.toDate,
  });

  @override
  List<Object?> get props => [status, searchKeyword, fromDate, toDate];
}
