import 'package:bloc/bloc.dart';
import 'package:injectable/injectable.dart';

import '../../repositories/operator_repository.dart';
import 'operator_dashboard_event.dart';
import 'operator_dashboard_state.dart';

@injectable
class OperatorDashboardBloc extends Bloc<OperatorDashboardEvent, OperatorDashboardState> {
  final OperatorRepository _repo;

  OperatorDashboardBloc(this._repo) : super(const OperatorDashboardState()) {
    on<OperatorDashboardFetched>(_onFetched);
  }

  Future<void> _onFetched(
      OperatorDashboardFetched event,
      Emitter<OperatorDashboardState> emit,
      ) async {
    emit(state.copyWith(status: OperatorDashboardStatus.loading, error: null));
    try {
      final stats = await _repo.getDashboard();
      emit(state.copyWith(status: OperatorDashboardStatus.success, stats: stats));
    } catch (e) {
      emit(state.copyWith(status: OperatorDashboardStatus.failure, error: e.toString()));
    }
  }
}
