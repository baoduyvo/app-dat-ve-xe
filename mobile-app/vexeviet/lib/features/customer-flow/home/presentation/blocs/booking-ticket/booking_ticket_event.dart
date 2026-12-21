part of 'booking_ticket_bloc.dart';

sealed class BookingTicketEvent extends Equatable {
  const BookingTicketEvent();

  @override
  List<Object> get props => [];
}

class SearchLocationEvent extends BookingTicketEvent {
  final String keyword;
  final SearchLocationType placeType;

  const SearchLocationEvent(this.keyword, this.placeType);

  @override
  List<Object> get props => [keyword, placeType];
}

class SearchTripEvent extends BookingTicketEvent {
  final TripSearchRequest request;

  const SearchTripEvent(this.request);

  @override
  List<Object> get props => [request];
}

class GetSeatsByTripEvent extends BookingTicketEvent {
  final int tripId;

  const GetSeatsByTripEvent(this.tripId);

  @override
  List<Object> get props => [];
}

class HoldSeatsEvent extends BookingTicketEvent {
  final HoldSeatsRequest request;

  const HoldSeatsEvent(this.request);

  @override
  List<Object> get props => [request];
}

class ReleaseSeatsEvent extends BookingTicketEvent {
  final int tripId;
  final List<String> seatNumbers;

  const ReleaseSeatsEvent({
    required this.tripId,
    required this.seatNumbers,
  });

  @override
  List<Object> get props => [tripId, seatNumbers];
}

class GetPickupDropoffEvent extends BookingTicketEvent {
  final int tripId;

  const GetPickupDropoffEvent(this.tripId);

  @override
  List<Object> get props => [tripId];
}

class GetActivePromotionsEvent extends BookingTicketEvent {
  const GetActivePromotionsEvent();

  @override
  List<Object> get props => [];
}

class ValidatePromotionEvent extends BookingTicketEvent {
  final String code;
  final int tripId;
  final double subtotal;

  const ValidatePromotionEvent({
    required this.code,
    required this.tripId,
    required this.subtotal,
  });

  @override
  List<Object> get props => [code, tripId, subtotal];
}

class CreateBookingEvent extends BookingTicketEvent {
  final BookingCreateRequest request;

  const CreateBookingEvent(this.request);

  @override
  List<Object> get props => [request];
}

class CreatePaymentUrlEvent extends BookingTicketEvent {
  final PaymentCreateUrlRequest request;

  const CreatePaymentUrlEvent(this.request);

  @override
  List<Object> get props => [request];
}

class GetPaymentDetailEvent extends BookingTicketEvent {
  final int paymentId;

  const GetPaymentDetailEvent(this.paymentId);

  @override
  List<Object> get props => [paymentId];
}

// Add WebSocket events
class SubscribeToTripSeatsEvent extends BookingTicketEvent {
  final int tripId;

  const SubscribeToTripSeatsEvent(this.tripId);

  @override
  List<Object> get props => [tripId];
}

class UnsubscribeFromTripSeatsEvent extends BookingTicketEvent {
  final int tripId;

  const UnsubscribeFromTripSeatsEvent(this.tripId);

  @override
  List<Object> get props => [tripId];
}

class SeatRealtimeUpdateEvent extends BookingTicketEvent {
  final SeatStatusUpdateMessage message;

  const SeatRealtimeUpdateEvent(this.message);

  @override
  List<Object> get props => [message];
}

class SeatBatchRealtimeUpdateEvent extends BookingTicketEvent {
  final SeatUpdateBatchMessage message;

  const SeatBatchRealtimeUpdateEvent(this.message);

  @override
  List<Object> get props => [message];
}
