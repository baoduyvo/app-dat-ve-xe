import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/booking_status.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/cancel_booking_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/my_booking_filter_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/cancel_booking_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/cancellation_fee_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/my_booking_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/repository/my_booking_repository.dart';

part 'my_booking_event.dart';
part 'my_booking_state.dart';

@injectable
class MyBookingBloc extends Bloc<MyBookingEvent, MyBookingState> {
  final MyBookingRepository myBookingRepo;

  MyBookingBloc({required this.myBookingRepo}) : super(const MyBookingState()) {
    on<GetMyBookingsEvent>(_onGetMyBookings);
    on<GetMyBookingsByStatusEvent>(_onGetMyBookingsByStatus);
    on<GetMyBookingDetailEvent>(_onGetMyBookingDetail);
    on<CancelMyBookingEvent>(_onCancelMyBooking);
    on<CalculateCancellationFeeEvent>(_onCalculateCancellationFee);
    on<MyBookingChangeTabEvent>(_onMyBookingChangeTab);
  }

  Future<void> _onGetMyBookings(
    GetMyBookingsEvent event,
    Emitter<MyBookingState> emit,
  ) async {
    emit(
      state.copyWith(
        status: MyBookingStatus.loading,
        currentFilter: event.request,
      ),
    );

    try {
      final bookings = await myBookingRepo.getMyBookingsWithFilter(
        event.request,
      );

      emit(state.copyWith(status: MyBookingStatus.success, bookings: bookings));
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onGetMyBookings: $e');
      emit(
        state.copyWith(
          status: MyBookingStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onGetMyBookingsByStatus(
    GetMyBookingsByStatusEvent event,
    Emitter<MyBookingState> emit,
  ) async {
    final request = MyBookingFilterRequest.forTab(event.status);
    add(GetMyBookingsEvent(request));
  }

  Future<void> _onGetMyBookingDetail(
    GetMyBookingDetailEvent event,
    Emitter<MyBookingState> emit,
  ) async {
    emit(state.copyWith(detailStatus: MyBookingDetailStatus.loading));

    try {
      final booking = await myBookingRepo.getMyBookingDetail(event.bookingId);

      emit(
        state.copyWith(
          detailStatus: MyBookingDetailStatus.success,
          bookingDetail: booking,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onGetMyBookingDetail: $e');
      emit(
        state.copyWith(
          detailStatus: MyBookingDetailStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onCancelMyBooking(
    CancelMyBookingEvent event,
    Emitter<MyBookingState> emit,
  ) async {
    emit(state.copyWith(cancelStatus: CancelBookingStatus.loading));

    try {
      final response = await myBookingRepo.cancelMyBooking(
        event.bookingId,
        event.request,
      );

      emit(
        state.copyWith(
          cancelStatus: CancelBookingStatus.success,
          cancelResponse: response,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onCancelMyBooking: $e');
      emit(
        state.copyWith(
          cancelStatus: CancelBookingStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onCalculateCancellationFee(
    CalculateCancellationFeeEvent event,
    Emitter<MyBookingState> emit,
  ) async {
    emit(state.copyWith(feeStatus: CancellationFeeStatus.loading));

    try {
      final fee = await myBookingRepo.calculateCancellationFee(event.bookingId);

      emit(
        state.copyWith(
          feeStatus: CancellationFeeStatus.success,
          feeResponse: fee,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onCalculateCancellationFee: $e');
      emit(
        state.copyWith(
          feeStatus: CancellationFeeStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  void _onMyBookingChangeTab(
    MyBookingChangeTabEvent event,
    Emitter<MyBookingState> emit,
  ) {
    emit(state.copyWith(indexTab: event.indexTab));
  }
}
