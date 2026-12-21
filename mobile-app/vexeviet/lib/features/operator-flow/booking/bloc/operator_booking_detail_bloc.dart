import 'package:flutter_bloc/flutter_bloc.dart';

import '../../repositories/operator_repository.dart';
import 'operator_booking_detail_event.dart';
import 'operator_booking_detail_state.dart';

class OperatorBookingDetailBloc
    extends Bloc<OperatorBookingDetailEvent, OperatorBookingDetailState> {
  final OperatorRepository repo;

  OperatorBookingDetailBloc(this.repo) : super(const OperatorBookingDetailState()) {
    on<OperatorBookingDetailFetched>(_onFetch);
  }

  Future<void> _onFetch(
    OperatorBookingDetailFetched event,
    Emitter<OperatorBookingDetailState> emit,
  ) async {
    try {
      emit(state.copyWith(status: OperatorBookingDetailStatus.loading, error: null));
      final detail = await repo.getOperatorBookingDetail(event.bookingId);
      emit(state.copyWith(status: OperatorBookingDetailStatus.success, detail: detail));
    } catch (e) {
      emit(state.copyWith(status: OperatorBookingDetailStatus.failure, error: e.toString()));
    }
  }
}
