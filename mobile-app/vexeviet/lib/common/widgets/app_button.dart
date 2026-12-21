import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

enum AppButtonType { primary, secondary, outline, text }

class AppButton extends StatelessWidget {
  final String label;
  final VoidCallback? onPressed;
  final AppButtonType type;
  final bool isLoading;
  final IconData? icon;
  final double? width;
  final Color? backgroundColor;
  final EdgeInsetsGeometry? padding;

  const AppButton({
    super.key,
    required this.label,
    this.onPressed,
    this.type = AppButtonType.primary,
    this.isLoading = false,
    this.icon,
    this.width,
    this.backgroundColor,
    this.padding,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    Color background;
    Color foreground;
    BorderSide? border;

    switch (type) {
      case AppButtonType.primary:
        background = backgroundColor ?? colorScheme.primary;
        foreground = colorScheme.onPrimary;
        border = BorderSide.none;
        break;
      case AppButtonType.secondary:
        background = backgroundColor ?? colorScheme.surface;
        foreground = colorScheme.primary;
        border = BorderSide(
          color: colorScheme.primary.withValues(alpha: 0.4),
          width: 1,
        );
        break;
      case AppButtonType.outline:
        background = backgroundColor ?? Colors.transparent;
        foreground = colorScheme.primary;
        border = BorderSide(
          color: colorScheme.primary.withValues(alpha: 0.5),
          width: 1.2,
        );
        break;
      case AppButtonType.text:
        background = backgroundColor ?? Colors.transparent;
        foreground = colorScheme.primary;
        border = BorderSide.none;
        break;
    }

    return SizedBox(
      width: width ?? MediaQuery.of(context).size.width,
      height: 48,
      child: ElevatedButton(
        style: ElevatedButton.styleFrom(
          padding: padding,
          elevation: type == AppButtonType.primary ? 3 : 0,
          backgroundColor: background,
          foregroundColor: foreground,
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(12),
            side: border,
          ),
        ),
        onPressed: isLoading ? null : onPressed,
        child: isLoading
            ? SizedBox(
                width: 22,
                height: 22,
                child: CircularProgressIndicator(
                  strokeWidth: 2.5,
                  color: foreground,
                ),
              )
            : Row(
                mainAxisAlignment: MainAxisAlignment.center,
                mainAxisSize: MainAxisSize.min,
                children: [
                  if (icon != null) ...[
                    Icon(icon, size: 18, color: foreground),
                    const SizedBox(width: 8),
                  ],
                  Text(
                    label,
                    style: context.textStyle14.copyWith(
                      fontSize: 15,
                      fontWeight: FontWeight.w600,
                      color: foreground,
                      letterSpacing: 0.2,
                    ),
                    overflow: TextOverflow.ellipsis,
                  ),
                ],
              ),
      ),
    );
  }
}
