import 'package:flutter_bloc/flutter_bloc.dart';

import '../../repositories/operator_repository.dart';
import 'operator_vehicle_detail_event.dart';
import 'operator_vehicle_detail_state.dart';

class OperatorVehicleDetailBloc
    extends Bloc<OperatorVehicleDetailEvent, OperatorVehicleDetailState> {
  final OperatorRepository repo;

  OperatorVehicleDetailBloc(this.repo)
      : super(const OperatorVehicleDetailState()) {
    on<OperatorVehicleDetailFetched>(_onFetch);
    on<OperatorVehicleCreated>(_onCreate);
    on<OperatorVehicleUpdated>(_onUpdate);
    on<OperatorVehicleDeleted>(_onDelete);
    on<OperatorVehicleDetailFlagsCleared>(_onClearFlags);
  }

  Future<void> _onFetch(
      OperatorVehicleDetailFetched event,
      Emitter<OperatorVehicleDetailState> emit,
      ) async {
    emit(state.copyWith(status: OperatorVehicleDetailStatus.loading, error: null));
    try {
      final detail = await repo.getVehicleDetail(event.id);
      emit(state.copyWith(
        status: OperatorVehicleDetailStatus.success,
        detail: detail,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorVehicleDetailStatus.failure,
        error: e.toString(),
      ));
    }
  }

  Future<void> _onCreate(
      OperatorVehicleCreated event,
      Emitter<OperatorVehicleDetailState> emit,
      ) async {
    emit(state.copyWith(status: OperatorVehicleDetailStatus.saving, error: null));
    try {
      final created = await repo.createVehicle(payload: event.payload);
      emit(state.copyWith(
        status: OperatorVehicleDetailStatus.success,
        detail: created,
        justSaved: true,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorVehicleDetailStatus.failure,
        error: e.toString(),
      ));
    }
  }

  Future<void> _onUpdate(
      OperatorVehicleUpdated event,
      Emitter<OperatorVehicleDetailState> emit,
      ) async {
    emit(state.copyWith(status: OperatorVehicleDetailStatus.saving, error: null));
    try {
      final updated = await repo.updateVehicle(id: event.id, payload: event.payload);
      emit(state.copyWith(
        status: OperatorVehicleDetailStatus.success,
        detail: updated,
        justSaved: true,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorVehicleDetailStatus.failure,
        error: e.toString(),
      ));
    }
  }

  Future<void> _onDelete(
      OperatorVehicleDeleted event,
      Emitter<OperatorVehicleDetailState> emit,
      ) async {
    emit(state.copyWith(status: OperatorVehicleDetailStatus.saving, error: null));
    try {
      await repo.deleteVehicle(event.id);
      emit(state.copyWith(
        status: OperatorVehicleDetailStatus.success,
        justSaved: true,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorVehicleDetailStatus.failure,
        error: e.toString(),
      ));
    }
  }

  void _onClearFlags(
      OperatorVehicleDetailFlagsCleared event,
      Emitter<OperatorVehicleDetailState> emit,
      ) {
    emit(state.copyWith(justSaved: false));
  }
}
