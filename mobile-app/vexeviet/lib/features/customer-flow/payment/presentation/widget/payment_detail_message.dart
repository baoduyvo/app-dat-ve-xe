import 'package:flutter/material.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

class PaymentDetailMessage extends StatelessWidget {
  final String message;

  const PaymentDetailMessage({super.key, required this.message});

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 16),
      child: Center(
        child: Text(
          message,
          style: context.textStyle16.copyWith(
            color: AppColor.muted,
            fontWeight: FontWeight.w500,
          ),
          textAlign: TextAlign.center,
        ),
      ),
    );
  }
}
