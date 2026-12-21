part of 'hold_countdown_bloc.dart';

class HoldCountdownState extends Equatable {
  final int secondsLeft;
  final bool isActive;

  const HoldCountdownState({
    this.secondsLeft = 0,
    this.isActive = false,
  });

  HoldCountdownState copyWith({
    int? secondsLeft,
    bool? isActive,
  }) {
    return HoldCountdownState(
      secondsLeft: secondsLeft ?? this.secondsLeft,
      isActive: isActive ?? this.isActive,
    );
  }

  @override
  List<Object?> get props => [secondsLeft, isActive];
}

