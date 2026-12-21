import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/models/websocket/seat_status_update_message.dart';
import 'package:vexeviet/common/models/websocket/seat_update_batch_message.dart';
import 'package:vexeviet/common/services/websocket_service.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/search_location_type.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/booking_create_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/hold_seats_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/promotion_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/validate_promotion_response.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/request/payment_create_url_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/booking_create_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/hold_seats_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/pickup_dropoff_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/search_location_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/trip_search_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_search_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_seats_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/repository/booking_ticket_repository.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/response/payment_create_url_response.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/response/payment_detail_response.dart';

part 'booking_ticket_event.dart';
part 'booking_ticket_state.dart';

@injectable
class BookingTicketBloc extends Bloc<BookingTicketEvent, BookingTicketState> {
  final WebSocketService webSocketService;
  final BookingTicketRepository bookingTicketRepo;

  BookingTicketBloc({
    required this.webSocketService,
    required this.bookingTicketRepo,
  }) : super(const BookingTicketState()) {
    on<SearchLocationEvent>(_onSearchLocation);
    on<SearchTripEvent>(_onSearchTrip);
    on<GetSeatsByTripEvent>(_onGetSeatsByTrip);

    on<HoldSeatsEvent>(_onHoldSeats);
    on<ReleaseSeatsEvent>(_onReleaseSeats);
    on<GetPickupDropoffEvent>(_onGetPickupDropoff);

    on<GetActivePromotionsEvent>(_onGetActivePromotions);
    on<ValidatePromotionEvent>(_onValidatePromotion);

    on<CreateBookingEvent>(_onCreateBooking);
    on<CreatePaymentUrlEvent>(_onCreatePaymentUrl);
    on<GetPaymentDetailEvent>(_onGetPaymentDetail);

    // WebSocket handlers
    on<SubscribeToTripSeatsEvent>(_onSubscribeToTripSeats);
    on<UnsubscribeFromTripSeatsEvent>(_onUnsubscribeFromTripSeats);
    on<SeatRealtimeUpdateEvent>(_onSeatRealtimeUpdate);
    on<SeatBatchRealtimeUpdateEvent>(_onSeatBatchRealtimeUpdate);

    // Setup WebSocket callbacks
    webSocketService.onSeatUpdate = (message) {
      add(SeatRealtimeUpdateEvent(message));
    };

    webSocketService.onBatchUpdate = (message) {
      add(SeatBatchRealtimeUpdateEvent(message));
    };
  }

  Future<void> _onSearchLocation(
    SearchLocationEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(
      state.copyWith(
        isLoading: true,
        searchTrip: state.searchTrip.copyWith(isSearching: true),
      ),
    );

    try {
      bool isFrom = event.placeType == SearchLocationType.from;

      final List<SearchLocationResponse> response;

      if (isFrom) {
        response = await bookingTicketRepo.getFromProvinces(
          keyword: event.keyword,
        );
      } else {
        response = await bookingTicketRepo.getToProvinces(
          keyword: event.keyword,
        );
      }

      emit(
        state.copyWith(
          isLoading: false,
          searchTrip: state.searchTrip.copyWith(
            isSearching: false,
            provinces: response,
          ),
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onSearchLocation: $e');
      emit(
        state.copyWith(
          isLoading: false,
          searchTrip: state.searchTrip.copyWith(isSearching: true),
        ),
      );
    }
  }

  Future<void> _onSearchTrip(
    SearchTripEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(
      state.copyWith(
        searchTrip: state.searchTrip.copyWith(result: SearchTripResult.loading),
      ),
    );

    try {
      final trips = await bookingTicketRepo.searchTrips(event.request);

      emit(
        state.copyWith(
          searchTrip: state.searchTrip.copyWith(
            result: SearchTripResult.success,
            trips: trips,
          ),
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onSearchTrip: $e');
      emit(
        state.copyWith(
          errorMessage: e.toString(),
          searchTrip: state.searchTrip.copyWith(result: SearchTripResult.error),
        ),
      );
    }
  }

  Future<void> _onGetSeatsByTrip(
    GetSeatsByTripEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(state.copyWith(getTripDetailStatus: GetTripDetailStatus.loading));

    try {
      final response = await bookingTicketRepo.getSeatsByTrip(event.tripId);

      emit(
        state.copyWith(
          getTripDetailStatus: GetTripDetailStatus.success,
          tripSeats: response,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onGetSeatsByTrip: $e');
      emit(
        state.copyWith(
          getTripDetailStatus: GetTripDetailStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onHoldSeats(
    HoldSeatsEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(state.copyWith(holdSeatsStatus: HoldSeatsStatus.loading));

    try {
      final response = await bookingTicketRepo.holdSeats(event.request);

      emit(
        state.copyWith(
          holdSeatsStatus: HoldSeatsStatus.success,
          holdSeats: response,
        ),
      );
    } catch (e) {
      emit(
        state.copyWith(
          holdSeatsStatus: HoldSeatsStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onReleaseSeats(
    ReleaseSeatsEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(state.copyWith(releaseSeatsStatus: ReleaseSeatsStatus.loading));

    try {
      await bookingTicketRepo.releaseSeats(event.tripId, event.seatNumbers);

      emit(state.copyWith(releaseSeatsStatus: ReleaseSeatsStatus.success));
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onReleaseSeats: $e');
      emit(
        state.copyWith(
          releaseSeatsStatus: ReleaseSeatsStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onGetPickupDropoff(
    GetPickupDropoffEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(state.copyWith(isLoading: true));

    try {
      final futures = [
        bookingTicketRepo.getPickupPoints(event.tripId),
        bookingTicketRepo.getDropoffPoints(event.tripId),
      ];

      final responses = await Future.wait(futures);
      final pickupPoints = responses[0];
      final dropoffPoints = responses[1];

      emit(
        state.copyWith(
          isLoading: false,
          pickupPoints: pickupPoints,
          dropoffPoints: dropoffPoints,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onGetPickupDropoff: $e');
      emit(state.copyWith(isLoading: false, errorMessage: e.toString()));
    }
  }

  Future<void> _onGetActivePromotions(
    GetActivePromotionsEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(
      state.copyWith(activePromotionsStatus: ActivePromotionsStatus.loading),
    );

    try {
      final promotions = await bookingTicketRepo.getActivePromotions();

      emit(
        state.copyWith(
          activePromotionsStatus: ActivePromotionsStatus.success,
          activePromotions: promotions,
        ),
      );
    } catch (e) {
      emit(
        state.copyWith(
          activePromotionsStatus: ActivePromotionsStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onValidatePromotion(
    ValidatePromotionEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(
      state.copyWith(validatePromotionStatus: ValidatePromotionStatus.loading),
    );

    try {
      final response = await bookingTicketRepo.validatePromotion(
        event.code,
        event.tripId,
        event.subtotal,
      );

      emit(
        state.copyWith(
          validatePromotionStatus: ValidatePromotionStatus.success,
          validatedPromotion: response,
        ),
      );
    } catch (e) {
      emit(
        state.copyWith(
          validatePromotionStatus: ValidatePromotionStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onCreateBooking(
    CreateBookingEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(state.copyWith(createBookingStatus: CreateBookingStatus.loading));

    try {
      final response = await bookingTicketRepo.createBooking(event.request);

      emit(
        state.copyWith(
          createBookingStatus: CreateBookingStatus.success,
          booking: response,
        ),
      );
    } catch (e) {
      emit(
        state.copyWith(
          createBookingStatus: CreateBookingStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onCreatePaymentUrl(
    CreatePaymentUrlEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(
      state.copyWith(createPaymentUrlStatus: CreatePaymentUrlStatus.loading),
    );

    try {
      final response = await bookingTicketRepo.createPaymentUrl(event.request);

      emit(
        state.copyWith(
          createPaymentUrlStatus: CreatePaymentUrlStatus.success,
          paymentUrl: response,
        ),
      );
    } catch (e) {
      emit(
        state.copyWith(
          createPaymentUrlStatus: CreatePaymentUrlStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onGetPaymentDetail(
    GetPaymentDetailEvent event,
    Emitter<BookingTicketState> emit,
  ) async {
    emit(state.copyWith(paymentDetailStatus: PaymentDetailStatus.loading));

    try {
      final response = await bookingTicketRepo.getPaymentDetail(
        event.paymentId,
      );

      emit(
        state.copyWith(
          paymentDetailStatus: PaymentDetailStatus.success,
          paymentDetail: response,
        ),
      );
    } catch (e) {
      emit(
        state.copyWith(
          paymentDetailStatus: PaymentDetailStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  void syncHoldSeatStatus() async {
    // final hold = await repo.getCurrentHold();
    // if (hold != null) {
    //   final seconds = hold.heldUntil.difference(DateTime.now()).inSeconds;
    //   add(StartHoldCountdown(seconds));
    // }
  }

  // WebSocket handlers
  void _onSubscribeToTripSeats(
    SubscribeToTripSeatsEvent event,
    Emitter<BookingTicketState> emit,
  ) {
    if (!webSocketService.isConnected) {
      webSocketService.connect();
    }
    webSocketService.subscribeToTripSeats(event.tripId);
    LoggerHelper.info('Subscribed to trip ${event.tripId} seat updates');
  }

  void _onUnsubscribeFromTripSeats(
    UnsubscribeFromTripSeatsEvent event,
    Emitter<BookingTicketState> emit,
  ) {
    webSocketService.unsubscribeFromTripSeats();
    LoggerHelper.info('Unsubscribed from trip seat updates');
  }

  void _onSeatRealtimeUpdate(
    SeatRealtimeUpdateEvent event,
    Emitter<BookingTicketState> emit,
  ) {
    final message = event.message;
    final currentTripSeats = state.tripSeats;

    // Update seat in the current trip seats
    final updatedFloors = currentTripSeats.floors.map((floor) {
      final updatedSeats = floor.seats.map((seat) {
        if (seat.seatNumber == message.seatNumber) {
          // Update seat status
          return seat.copyWith(
            status: message.seatStatus,
            heldByMe: false, // This will be determined by backend
          );
        }
        return seat;
      }).toList();

      return floor.copyWith(seats: updatedSeats);
    }).toList();

    final updatedTripSeats = currentTripSeats.copyWith(floors: updatedFloors);

    emit(
      state.copyWith(tripSeats: updatedTripSeats, lastRealtimeUpdate: message),
    );

    LoggerHelper.info(
      'Updated seat ${message.seatNumber} to ${message.status}',
    );
  }

  void _onSeatBatchRealtimeUpdate(
    SeatBatchRealtimeUpdateEvent event,
    Emitter<BookingTicketState> emit,
  ) {
    final batch = event.message;
    final currentTripSeats = state.tripSeats;

    // Create a map for quick lookup
    final seatUpdates = {
      for (var update in batch.seats) update.seatNumber: update,
    };

    // Update all seats in batch
    final updatedFloors = currentTripSeats.floors.map((floor) {
      final updatedSeats = floor.seats.map((seat) {
        final update = seatUpdates[seat.seatNumber];
        if (update != null) {
          return seat.copyWith(status: update.seatStatus, heldByMe: false);
        }
        return seat;
      }).toList();

      return floor.copyWith(seats: updatedSeats);
    }).toList();

    final updatedTripSeats = currentTripSeats.copyWith(floors: updatedFloors);

    emit(state.copyWith(tripSeats: updatedTripSeats, lastBatchUpdate: batch));

    LoggerHelper.info('Batch updated ${batch.seats.length} seats');
  }

  @override
  Future<void> close() {
    webSocketService.dispose();
    return super.close();
  }
}
