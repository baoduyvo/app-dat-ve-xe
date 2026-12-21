import 'package:equatable/equatable.dart';

abstract class OperatorBookingDetailEvent extends Equatable {
  const OperatorBookingDetailEvent();

  @override
  List<Object?> get props => [];
}

class OperatorBookingDetailFetched extends OperatorBookingDetailEvent {
  final int bookingId;

  const OperatorBookingDetailFetched(this.bookingId);

  @override
  List<Object?> get props => [bookingId];
}
