import 'dart:async';

import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';

part 'hold_countdown_event.dart';
part 'hold_countdown_state.dart';

@singleton
class HoldCountdownBloc
    extends Bloc<HoldCountdownEvent, HoldCountdownState> {
  Timer? _timer;

  HoldCountdownBloc() : super(const HoldCountdownState()) {
    on<StartHoldCountdown>(_onStart);
    on<TickHoldCountdown>(_onTick);
    on<StopHoldCountdown>(_onStop);
    on<ExpireHoldCountdown>(_onExpire);
  }

  void _onStart(
    StartHoldCountdown event,
    Emitter<HoldCountdownState> emit,
  ) {
    _timer?.cancel();

    emit(state.copyWith(
      secondsLeft: event.seconds,
      isActive: true,
    ));

    _timer = Timer.periodic(const Duration(seconds: 1), (timer) {
      final next = state.secondsLeft - 1;

      if (next <= 0) {
        add(ExpireHoldCountdown());
      } else {
        add(TickHoldCountdown(next));
      }
    });
  }

  void _onTick(
    TickHoldCountdown event,
    Emitter<HoldCountdownState> emit,
  ) {
    emit(state.copyWith(secondsLeft: event.seconds));
  }

  void _onStop(
    StopHoldCountdown event,
    Emitter<HoldCountdownState> emit,
  ) {
    _timer?.cancel();
    emit(const HoldCountdownState());
  }

  void _onExpire(
    ExpireHoldCountdown event,
    Emitter<HoldCountdownState> emit,
  ) {
    _timer?.cancel();
    emit(const HoldCountdownState(secondsLeft: 0, isActive: false));
  }

  @override
  Future<void> close() {
    _timer?.cancel();
    return super.close();
  }
}

