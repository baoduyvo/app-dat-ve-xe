import 'package:flutter_bloc/flutter_bloc.dart';

import '../../repositories/operator_repository.dart';
import 'operator_bookings_event.dart';
import 'operator_bookings_state.dart';

// Re-export for convenience
export 'operator_bookings_event.dart';
export 'operator_bookings_state.dart';

class OperatorBookingsBloc extends Bloc<OperatorBookingsEvent, OperatorBookingsState> {
  final OperatorRepository repo;

  OperatorBookingsBloc(this.repo) : super(const OperatorBookingsState()) {
    on<OperatorBookingsFetched>(_onFetch);
    on<OperatorBookingsLoadMore>(_onLoadMore);
    on<OperatorBookingsFilterChanged>(_onFilterChanged);
  }

  Future<void> _onFilterChanged(
      OperatorBookingsFilterChanged event,
      Emitter<OperatorBookingsState> emit,
      ) async {
    emit(
      state.copyWith(
        filterStatus: event.status,
        clearFilterStatus: event.status == null,

        searchKeyword: event.searchKeyword,
        clearSearchKeyword: event.searchKeyword == null,

        fromDate: event.fromDate,
        clearFromDate: event.fromDate == null,

        toDate: event.toDate,
        clearToDate: event.toDate == null,
      ),
    );

    add(const OperatorBookingsFetched(refresh: true));
  }

  Future<void> _onFetch(
      OperatorBookingsFetched event,
      Emitter<OperatorBookingsState> emit,
      ) async {
    try {
      final nextPage = event.refresh ? 0 : state.page;

      if (event.refresh) {
        emit(
          state.copyWith(
            status: OperatorBookingsStatus.loading,
            bookings: const [],
            page: 0,
            hasReachedMax: false,
            error: null,
          ),
        );
      } else {
        emit(state.copyWith(status: OperatorBookingsStatus.loading, error: null));
      }

      final res = await repo.getOperatorBookings(
        status: state.filterStatus,
        searchKeyword: state.searchKeyword,
        fromDate: state.fromDate,
        toDate: state.toDate,
        page: nextPage,
        size: 10,
      );

      final newList = event.refresh ? res.content : [...state.bookings, ...res.content];
      final reachedMax = res.last || res.content.isEmpty;

      emit(
        state.copyWith(
          status: OperatorBookingsStatus.success,
          bookings: newList,
          page: nextPage + 1,
          hasReachedMax: reachedMax,
        ),
      );
    } catch (e) {
      emit(state.copyWith(status: OperatorBookingsStatus.failure, error: e.toString()));
    }
  }

  Future<void> _onLoadMore(
      OperatorBookingsLoadMore event,
      Emitter<OperatorBookingsState> emit,
      ) async {
    if (state.hasReachedMax || state.status == OperatorBookingsStatus.loading) return;
    add(const OperatorBookingsFetched(refresh: false));
  }
}
