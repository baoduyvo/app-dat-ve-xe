import 'package:bloc/bloc.dart';
import 'package:injectable/injectable.dart';

import '../../repositories/operator_repository.dart';
import 'operator_register_event.dart';
import 'operator_register_state.dart';

@injectable
class OperatorRegisterBloc
    extends Bloc<OperatorRegisterEvent, OperatorRegisterState> {
  final OperatorRepository _repo;

  OperatorRegisterBloc(this._repo)
      : super(const OperatorRegisterState()) {
    on<OperatorRegisterSubmitted>(_onSubmitted);
  }

  Future<void> _onSubmitted(
      OperatorRegisterSubmitted event,
      Emitter<OperatorRegisterState> emit,
      ) async {
    emit(state.copyWith(status: OperatorRegisterStatus.loading));
    try {
      final res = await _repo.registerOperator(
        request: event.request,
        file: event.file,
      );
      emit(state.copyWith(
        status: OperatorRegisterStatus.success,
        operatorInfo: res.operatorInfo,
      ));
    } catch (e) {
      emit(state.copyWith(
        status: OperatorRegisterStatus.failure,
        error: e.toString(),
      ));
    }
  }
}
