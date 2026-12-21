import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:local_auth/local_auth.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';

class BiometricSetupDialog extends StatelessWidget {
  final VoidCallback onEnableNow;
  final VoidCallback onMaybeLater;
  final List<BiometricType> availableBiometrics;

  const BiometricSetupDialog({
    super.key,
    required this.onEnableNow,
    required this.onMaybeLater,
    this.availableBiometrics = const [],
  });

  String _getBiometricName(BuildContext context) {
    if (availableBiometrics.contains(BiometricType.face)) {
      return context.tr('biometric_face_id');
    }
    if (availableBiometrics.contains(BiometricType.fingerprint)) {
      return context.tr('biometric_fingerprint');
    }
    return context.tr('biometric_generic');
  }

  IconData _getBiometricIcon() {
    if (availableBiometrics.contains(BiometricType.face)) {
      return Icons.face;
    }
    return Icons.fingerprint;
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final biometricName = _getBiometricName(context);

    return Dialog(
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20)),
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            // Icon
            Container(
              width: 80,
              height: 80,
              decoration: BoxDecoration(
                color: colorScheme.primary.withValues(alpha: 0.1),
                shape: BoxShape.circle,
              ),
              child: Icon(
                _getBiometricIcon(),
                size: 40,
                color: colorScheme.primary,
              ),
            ),

            const SizedBox(height: 20),

            // Title
            Text(
              context.tr(
                'biometric_setup_title',
                namedArgs: {'biometric': biometricName},
              ),
              style: context.textStyle18.copyWith(
                fontWeight: FontWeight.w700,
                color: colorScheme.onSurface,
              ),
              textAlign: TextAlign.center,
            ),

            const SizedBox(height: 12),

            // Description
            Text(
              context.tr('biometric_setup_description'),
              style: context.textStyle14.copyWith(
                color: colorScheme.onSurface.withValues(alpha: 0.7),
              ),
              textAlign: TextAlign.center,
            ),

            const SizedBox(height: 24),

            // Benefits list
            _buildBenefit(
              icon: Icons.speed,
              text: context.tr('biometric_setup_benefit_fast'),
              colorScheme: colorScheme,
            ),
            const SizedBox(height: 12),
            _buildBenefit(
              icon: Icons.security,
              text: context.tr(
                'biometric_setup_benefit_secure',
                namedArgs: {'biometric': biometricName},
              ),
              colorScheme: colorScheme,
            ),
            const SizedBox(height: 12),
            _buildBenefit(
              icon: Icons.lock_outline,
              text: context.tr('biometric_setup_benefit_encrypted'),
              colorScheme: colorScheme,
            ),

            const SizedBox(height: 28),

            // Buttons
            Row(
              children: [
                Expanded(
                  child: AppButton(
                    label: context.tr('biometric_setup_later'),
                    onPressed: onMaybeLater,
                    type: AppButtonType.outline,
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: AppButton(
                    label: context.tr('biometric_setup_enable_now'),
                    onPressed: onEnableNow,
                    type: AppButtonType.primary,
                  ),
                ),
              ],
            ),

            const SizedBox(height: 8),

            // Note
            Text(
              context.tr('biometric_setup_note'),
              style: context.textStyle12.copyWith(
                color: colorScheme.onSurface.withValues(alpha: 0.5),
              ),
              textAlign: TextAlign.center,
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildBenefit({
    required IconData icon,
    required String text,
    required ColorScheme colorScheme,
  }) {
    return Row(
      children: [
        Icon(icon, size: 20, color: colorScheme.primary),
        const SizedBox(width: 12),
        Expanded(
          child: Text(
            text,
            style: TextStyle(
              fontSize: 14,
              color: colorScheme.onSurface.withValues(alpha: 0.8),
            ),
          ),
        ),
      ],
    );
  }
}

/// Helper function to show biometric setup dialog
Future<bool?> showBiometricSetupDialog(
  BuildContext context, {
  List<BiometricType>? availableBiometrics,
}) {
  return showDialog<bool>(
    context: context,
    barrierDismissible: false,
    builder: (context) => BiometricSetupDialog(
      availableBiometrics: availableBiometrics ?? [],
      onEnableNow: () => Navigator.of(context).pop(true),
      onMaybeLater: () => Navigator.of(context).pop(false),
    ),
  );
}
