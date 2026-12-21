part of 'payment_bloc.dart';

sealed class PaymentEvent extends Equatable {
  const PaymentEvent();

  @override
  List<Object> get props => [];
}

class LoadPaymentByBookingId extends PaymentEvent {
  final int bookingId;

  const LoadPaymentByBookingId(this.bookingId);

  @override
  List<Object> get props => [bookingId];
}
