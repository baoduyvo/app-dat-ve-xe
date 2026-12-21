import 'package:bloc/bloc.dart';
import 'package:injectable/injectable.dart';

import '../../repositories/operator_repository.dart';
import 'operator_routes_event.dart';
import 'operator_routes_state.dart';

@injectable
class OperatorRoutesBloc
    extends Bloc<OperatorRoutesEvent, OperatorRoutesState> {
  final OperatorRepository _repo;

  OperatorRoutesBloc(this._repo) : super(const OperatorRoutesState()) {
    on<OperatorRoutesFetched>(_onFetched);
  }

  Future<void> _onFetched(
      OperatorRoutesFetched event,
      Emitter<OperatorRoutesState> emit,
      ) async {
    emit(state.copyWith(status: OperatorRoutesStatus.loading));
    try {
      final res = await _repo.getRoutes(page: event.page, size: event.size);
      emit(state.copyWith(
        status: OperatorRoutesStatus.success,
        routes: res.routes,
        page: res.pageable?.pageNumber ?? event.page,
        totalPage: res.pageable?.totalPage ?? 0,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorRoutesStatus.failure,
        error: e.toString(),
      ));
    }
  }
}
