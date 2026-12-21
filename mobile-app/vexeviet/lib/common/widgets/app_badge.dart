import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

class AppBadge extends StatelessWidget {
  final String label;
  final Color? color;
  final Color? textColor;
  final EdgeInsetsGeometry padding;
  final double fontSize;
  final bool isDot;

  const AppBadge({
    super.key,
    required this.label,
    this.color,
    this.textColor,
    this.padding = const EdgeInsets.symmetric(horizontal: 8, vertical: 3),
    this.fontSize = 12,
    this.isDot = false,
  });

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final bgColor = color ?? colorScheme.primary;
    final txtColor = textColor ?? colorScheme.onPrimary;

    if (isDot) {
      return Container(
        width: 10,
        height: 10,
        decoration: BoxDecoration(
          color: bgColor,
          shape: BoxShape.circle,
        ),
      );
    }

    return Container(
      padding: padding,
      decoration: BoxDecoration(
        color: bgColor,
        borderRadius: BorderRadius.circular(50),
      ),
      child: Text(
        label,
        style: context.textStyle12.copyWith(
          fontSize: fontSize,
          fontWeight: FontWeight.w600,
          color: txtColor,
          height: 1,
        ),
      ),
    );
  }
}
