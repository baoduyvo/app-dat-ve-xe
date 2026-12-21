import 'package:flutter_bloc/flutter_bloc.dart';

import '../../repositories/operator_repository.dart';
import 'operator_vehicles_event.dart';
import 'operator_vehicles_state.dart';

class OperatorVehiclesBloc extends Bloc<OperatorVehiclesEvent, OperatorVehiclesState> {
  final OperatorRepository _repo;

  OperatorVehiclesBloc(this._repo) : super(const OperatorVehiclesState()) {
    on<OperatorVehiclesFetched>(_onFetched);
    on<OperatorVehicleDeleted>(_onDeleted);
  }

  Future<void> _onFetched(
      OperatorVehiclesFetched event,
      Emitter<OperatorVehiclesState> emit,
      ) async {
    emit(state.copyWith(status: OperatorVehiclesStatus.loading, error: null));
    try {
      final res = await _repo.getVehicles();
      emit(state.copyWith(
        status: OperatorVehiclesStatus.success,
        vehicles: res.vehicles,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorVehiclesStatus.failure,
        error: e.toString(),
      ));
    }
  }

  Future<void> _onDeleted(
      OperatorVehicleDeleted event,
      Emitter<OperatorVehiclesState> emit,
      ) async {
    // set loading để user thấy đang xử lý
    emit(state.copyWith(status: OperatorVehiclesStatus.loading, error: null));
    try {
      await _repo.deleteVehicle(event.id);
      // Sau khi delete, fetch lại list để đồng bộ với backend
      final res = await _repo.getVehicles();
      emit(state.copyWith(
        status: OperatorVehiclesStatus.success,
        vehicles: res.vehicles,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorVehiclesStatus.failure,
        error: e.toString(),
      ));
    }
  }
}
