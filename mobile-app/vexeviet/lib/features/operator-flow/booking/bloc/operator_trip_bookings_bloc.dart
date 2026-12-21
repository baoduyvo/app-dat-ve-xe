import 'package:flutter_bloc/flutter_bloc.dart';

import '../../repositories/operator_repository.dart';
import 'operator_trip_bookings_event.dart';
import 'operator_trip_bookings_state.dart';

class OperatorTripBookingsBloc
    extends Bloc<OperatorTripBookingsEvent, OperatorTripBookingsState> {
  final OperatorRepository repo;

  OperatorTripBookingsBloc(this.repo) : super(const OperatorTripBookingsState()) {
    on<OperatorTripBookingsFetched>(_onFetch);
  }

  Future<void> _onFetch(
    OperatorTripBookingsFetched event,
    Emitter<OperatorTripBookingsState> emit,
  ) async {
    try {
      emit(state.copyWith(status: OperatorTripBookingsStatus.loading, error: null));
      final list = await repo.getOperatorBookingsByTrip(event.tripId);
      emit(state.copyWith(status: OperatorTripBookingsStatus.success, bookings: list));
    } catch (e) {
      emit(state.copyWith(status: OperatorTripBookingsStatus.failure, error: e.toString()));
    }
  }
}
