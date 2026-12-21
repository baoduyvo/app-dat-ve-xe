import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

class AppLoader extends StatelessWidget {
  final String? message;
  final bool fullscreen;
  final double size;
  final Color? color;

  const AppLoader({
    super.key,
    this.message,
    this.fullscreen = false,
    this.size = 48,
    this.color,
  });

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final effectiveColor = color ?? colorScheme.primary;

    final loaderContent = Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        SizedBox(
          width: size,
          height: size,
          child: CircularProgressIndicator(
            strokeWidth: 3,
            color: effectiveColor,
          ),
        ),
        if (message != null) ...[
          const SizedBox(height: 16),
          Text(
            message!,
            style: context.textStyle14.copyWith(
              fontWeight: FontWeight.w500,
              color: colorScheme.onSurface.withValues(alpha: 0.8),
            ),
            textAlign: TextAlign.center,
          ),
        ],
      ],
    );

    if (!fullscreen) {
      return loaderContent;
    }

    return Container(
      color: colorScheme.surface.withValues(alpha: 0.8),
      width: double.infinity,
      height: double.infinity,
      child: Center(child: loaderContent),
    );
  }
}

class AppLoadingOverlay {
  static void show(BuildContext context, {String? message}) {
    showGeneralDialog(
      context: context,
      barrierDismissible: false,
      barrierLabel: 'Loading',
      barrierColor: Colors.black.withValues(alpha: 0.4),
      pageBuilder: (_, __, ___) {
        return Center(
          child: AppLoader(
            fullscreen: false,
            message: message ?? "Please wait...",
          ),
        );
      },
    );
  }

  static void hide(BuildContext context) {
    if (Navigator.canPop(context)) Navigator.pop(context);
  }
}
