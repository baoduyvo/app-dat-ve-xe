import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/blocs/hold-countdown/hold_countdown_bloc.dart';

class HoldSeatBarCountdown extends StatelessWidget {
  const HoldSeatBarCountdown({super.key});

  @override
  Widget build(BuildContext context) {
    return BlocBuilder<HoldCountdownBloc, HoldCountdownState>(
      builder: (__, state) {
        if (state.secondsLeft <= 0) return const SizedBox();

        final min = state.secondsLeft ~/ 60;
        final sec = state.secondsLeft % 60;

        return Positioned(
          bottom: 60,
          left: 16,
          right: 16,
          child: AppCard(
            padding: const EdgeInsets.all(14),
            color: AppColor.darkText,
            child: Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text(
                  "Ghế đang được giữ",
                  style: context.textStyle16.copyWith(color: Colors.white),
                ),
                Text(
                  "$min:${sec.toString().padLeft(2, '0')}",
                  style: context.textStyle18.copyWith(
                    color: Colors.orange,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ],
            ),
          ),
        );
      },
    );
  }
}
