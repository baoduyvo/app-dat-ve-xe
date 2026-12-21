import 'package:flutter_bloc/flutter_bloc.dart';

import '../../repositories/operator_repository.dart';
import 'operator_trips_event.dart';
import 'operator_trips_state.dart';

class OperatorTripsBloc extends Bloc<OperatorTripsEvent, OperatorTripsState> {
  final OperatorRepository repo;

  OperatorTripsBloc(this.repo) : super(const OperatorTripsState()) {
    on<OperatorTripsFetched>(_onFetch);
    on<OperatorTripDeletedRequested>(_onDelete);
  }

  Future<void> _onFetch(
      OperatorTripsFetched event,
      Emitter<OperatorTripsState> emit,
      ) async {
    emit(state.copyWith(status: OperatorTripsStatus.loading, error: null));
    try {
      final res = await repo.getTrips();
      emit(state.copyWith(
        status: OperatorTripsStatus.success,
        trips: res.trips,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorTripsStatus.failure,
        error: e.toString(),
      ));
    }
  }

  Future<void> _onDelete(
      OperatorTripDeletedRequested event,
      Emitter<OperatorTripsState> emit,
      ) async {
    // giữ list hiện tại, chỉ set deleting flag
    emit(state.copyWith(status: OperatorTripsStatus.loading, error: null));
    try {
      await repo.deleteTrip(event.id);

      // fetch lại list cho chắc
      final res = await repo.getTrips();
      emit(state.copyWith(
        status: OperatorTripsStatus.success,
        trips: res.trips,
      ));
    } catch (e) {
      emit(state.copyWith(status: OperatorTripsStatus.failure, error: e.toString()));
    }
  }
}
