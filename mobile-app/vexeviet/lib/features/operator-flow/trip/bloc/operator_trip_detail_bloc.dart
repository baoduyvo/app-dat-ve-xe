import 'package:flutter_bloc/flutter_bloc.dart';

import '../../repositories/operator_repository.dart';
import 'operator_trip_detail_event.dart';
import 'operator_trip_detail_state.dart';

class OperatorTripDetailBloc
    extends Bloc<OperatorTripDetailEvent, OperatorTripDetailState> {
  final OperatorRepository repo;

  OperatorTripDetailBloc(this.repo) : super(const OperatorTripDetailState()) {
    on<OperatorTripDetailFetched>(_onFetch);
    on<OperatorTripUpdated>(_onUpdate);
    on<OperatorTripCreated>(_onCreate);
    on<OperatorTripDeleted>(_onDelete);
    on<OperatorTripDetailFlagsCleared>(_onClearFlags);
  }

  void _onClearFlags(
      OperatorTripDetailFlagsCleared event,
      Emitter<OperatorTripDetailState> emit,
      ) {
    emit(state.copyWith(justSaved: false, justDeleted: false));
  }

  Future<void> _onFetch(
      OperatorTripDetailFetched event,
      Emitter<OperatorTripDetailState> emit,
      ) async {
    emit(state.copyWith(
      status: OperatorTripDetailStatus.loading,
      error: null,
      justSaved: false,
      justDeleted: false,
    ));
    try {
      final detail = await repo.getTripDetail(event.id);
      emit(state.copyWith(
        status: OperatorTripDetailStatus.success,
        detail: detail,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorTripDetailStatus.failure,
        error: e.toString(),
      ));
    }
  }

  Future<void> _onUpdate(
      OperatorTripUpdated event,
      Emitter<OperatorTripDetailState> emit,
      ) async {
    emit(state.copyWith(
      status: OperatorTripDetailStatus.saving,
      error: null,
      justSaved: false,
      justDeleted: false,
    ));
    try {
      final detail = await repo.updateTrip(id: event.id, payload: event.payload);
      emit(state.copyWith(
        status: OperatorTripDetailStatus.success,
        detail: detail,
        justSaved: true,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorTripDetailStatus.failure,
        error: e.toString(),
      ));
    }
  }

  Future<void> _onCreate(
      OperatorTripCreated event,
      Emitter<OperatorTripDetailState> emit,
      ) async {
    emit(state.copyWith(
      status: OperatorTripDetailStatus.saving,
      error: null,
      justSaved: false,
      justDeleted: false,
    ));
    try {
      final created = await repo.createTrip(payload: event.payload);
      emit(state.copyWith(
        status: OperatorTripDetailStatus.success,
        detail: created,
        justSaved: true,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorTripDetailStatus.failure,
        error: e.toString(),
      ));
    }
  }

  Future<void> _onDelete(
      OperatorTripDeleted event,
      Emitter<OperatorTripDetailState> emit,
      ) async {
    emit(state.copyWith(
      status: OperatorTripDetailStatus.saving,
      error: null,
      justSaved: false,
      justDeleted: false,
    ));
    try {
      await repo.deleteTrip(event.id);
      emit(state.copyWith(
        status: OperatorTripDetailStatus.success,
        justDeleted: true,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorTripDetailStatus.failure,
        error: e.toString(),
      ));
    }
  }
}
