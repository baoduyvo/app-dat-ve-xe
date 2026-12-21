part of 'my_booking_bloc.dart';

sealed class MyBookingEvent extends Equatable {
  const MyBookingEvent();

  @override
  List<Object> get props => [];
}

class GetMyBookingsEvent extends MyBookingEvent {
  final MyBookingFilterRequest request;

  const GetMyBookingsEvent(this.request);

  @override
  List<Object> get props => [request];
}

class GetMyBookingsByStatusEvent extends MyBookingEvent {
  final BookingStatus status;

  const GetMyBookingsByStatusEvent(this.status);

  @override
  List<Object> get props => [status];
}

class GetMyBookingDetailEvent extends MyBookingEvent {
  final int bookingId;

  const GetMyBookingDetailEvent(this.bookingId);

  @override
  List<Object> get props => [bookingId];
}

class CancelMyBookingEvent extends MyBookingEvent {
  final int bookingId;
  final CancelBookingRequest request;

  const CancelMyBookingEvent(this.bookingId, this.request);

  @override
  List<Object> get props => [bookingId, request];
}

class CalculateCancellationFeeEvent extends MyBookingEvent {
  final int bookingId;

  const CalculateCancellationFeeEvent(this.bookingId);

  @override
  List<Object> get props => [bookingId];
}

class MyBookingChangeTabEvent extends MyBookingEvent {
  final int indexTab;

  const MyBookingChangeTabEvent(this.indexTab);

  @override
  List<Object> get props => [indexTab];
}
