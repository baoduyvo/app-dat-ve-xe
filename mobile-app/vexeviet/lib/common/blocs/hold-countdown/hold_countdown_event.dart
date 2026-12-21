part of 'hold_countdown_bloc.dart';

abstract class HoldCountdownEvent extends Equatable {
  const HoldCountdownEvent();
  @override
  List<Object?> get props => [];
}

class StartHoldCountdown extends HoldCountdownEvent {
  final int seconds;
  const StartHoldCountdown(this.seconds);

  @override
  List<Object?> get props => [seconds];
}

class TickHoldCountdown extends HoldCountdownEvent {
  final int seconds;
  const TickHoldCountdown(this.seconds);

  @override
  List<Object?> get props => [seconds];
}

class StopHoldCountdown extends HoldCountdownEvent {}

class ExpireHoldCountdown extends HoldCountdownEvent {}

