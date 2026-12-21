import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/response/payment_detail_response.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/repository/payment_repository.dart';

part 'payment_event.dart';
part 'payment_state.dart';

@injectable
class PaymentBloc extends Bloc<PaymentEvent, PaymentState> {
  final PaymentRepository repository;

  PaymentBloc(this.repository) : super(PaymentState.initial()) {
    on<LoadPaymentByBookingId>(_onLoadPaymentByBookingId);
  }

  Future<void> _onLoadPaymentByBookingId(
    LoadPaymentByBookingId event,
    Emitter<PaymentState> emit,
  ) async {
    emit(state.copyWith(status: PaymentStateStatus.loading));
    try {
      final payment = await repository.getByBookingId(event.bookingId);

      emit(
        state.copyWith(
          status: PaymentStateStatus.success,
          paymentDetail: payment,
        ),
      );
    } catch (e) {
      emit(
        state.copyWith(
          status: PaymentStateStatus.failed,
          errorMessage: e.toString(),
        ),
      );
    }
  }
}
