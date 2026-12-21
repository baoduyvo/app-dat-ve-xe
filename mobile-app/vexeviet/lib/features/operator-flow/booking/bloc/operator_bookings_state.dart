import 'package:equatable/equatable.dart';
import '../../models/operator_booking.dart';

enum OperatorBookingsStatus { initial, loading, success, failure }

class OperatorBookingsState extends Equatable {
  final OperatorBookingsStatus status;
  final List<OperatorBooking> bookings;
  final int page;
  final bool hasReachedMax;
  final String? error;

  final String? filterStatus;
  final String? searchKeyword;
  final DateTime? fromDate;
  final DateTime? toDate;

  const OperatorBookingsState({
    this.status = OperatorBookingsStatus.initial,
    this.bookings = const [],
    this.page = 0,
    this.hasReachedMax = false,
    this.error,
    this.filterStatus,
    this.searchKeyword,
    this.fromDate,
    this.toDate,
  });

  OperatorBookingsState copyWith({
    OperatorBookingsStatus? status,
    List<OperatorBooking>? bookings,
    int? page,
    bool? hasReachedMax,
    String? error,

    String? filterStatus,
    bool clearFilterStatus = false,

    String? searchKeyword,
    bool clearSearchKeyword = false,

    DateTime? fromDate,
    bool clearFromDate = false,

    DateTime? toDate,
    bool clearToDate = false,
  }) {
    return OperatorBookingsState(
      status: status ?? this.status,
      bookings: bookings ?? this.bookings,
      page: page ?? this.page,
      hasReachedMax: hasReachedMax ?? this.hasReachedMax,
      error: error,

      filterStatus: clearFilterStatus ? null : (filterStatus ?? this.filterStatus),
      searchKeyword: clearSearchKeyword ? null : (searchKeyword ?? this.searchKeyword),

      fromDate: clearFromDate ? null : (fromDate ?? this.fromDate),
      toDate: clearToDate ? null : (toDate ?? this.toDate),
    );
  }

  @override
  List<Object?> get props => [
    status,
    bookings,
    page,
    hasReachedMax,
    error,
    filterStatus,
    searchKeyword,
    fromDate,
    toDate,
  ];
}
