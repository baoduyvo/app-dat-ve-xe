import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';

enum AppDialogType { info, success, warning, error }

class AppDialog extends StatelessWidget {
  final String title;
  final String description;
  final AppDialogType type;
  final String? confirmText;
  final String? cancelText;
  final VoidCallback? onConfirm;
  final VoidCallback? onCancel;
  final bool isLoading;

  const AppDialog({
    super.key,
    required this.title,
    required this.description,
    this.type = AppDialogType.info,
    this.confirmText,
    this.cancelText,
    this.onConfirm,
    this.onCancel,
    this.isLoading = false,
  });

  IconData _iconForType() {
    switch (type) {
      case AppDialogType.success:
        return Icons.check_circle_rounded;
      case AppDialogType.warning:
        return Icons.warning_amber_rounded;
      case AppDialogType.error:
        return Icons.error_rounded;
      case AppDialogType.info:
        return Icons.info_rounded;
    }
  }

  Color _colorForType(ColorScheme colorScheme) {
    switch (type) {
      case AppDialogType.success:
        return Colors.green.shade600;
      case AppDialogType.warning:
        return Colors.amber.shade700;
      case AppDialogType.error:
        return Colors.red.shade500;
      case AppDialogType.info:
        return colorScheme.primary;
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final Color iconColor = _colorForType(colorScheme);
    final bool hasActions = confirmText != null || cancelText != null;

    return Dialog(
      insetPadding: const EdgeInsets.symmetric(horizontal: 32, vertical: 24),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(18)),
      elevation: 8,
      backgroundColor: colorScheme.surface,
      child: Padding(
        padding: const EdgeInsets.all(24.0),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(_iconForType(), color: iconColor, size: 48),
            const SizedBox(height: 16),
            Text(
              title,
              textAlign: TextAlign.center,
              style: context.textStyle18.copyWith(
                fontWeight: FontWeight.w700,
                color: colorScheme.onSurface,
              ),
            ),
            const SizedBox(height: 12),
            Text(
              description,
              textAlign: TextAlign.center,
              style: context.textStyle14.copyWith(
                fontWeight: FontWeight.w400,
                color: colorScheme.onSurface.withValues(alpha: 0.8),
                height: 1.5,
              ),
            ),
            const SizedBox(height: 24),
            if (hasActions)
              Row(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  if (cancelText != null) ...[
                    Expanded(
                      child: AppButton(
                        label: cancelText!,
                        onPressed: onCancel,
                        type: AppButtonType.outline,
                      ),
                    ),
                    const SizedBox(width: 12),
                  ],
                  if (confirmText != null)
                    Expanded(
                      child: AppButton(
                        label: confirmText!,
                        isLoading: isLoading,
                        onPressed: onConfirm,
                        type: AppButtonType.primary,
                      ),
                    ),
                ],
              ),
          ],
        ),
      ),
    );
  }
}
