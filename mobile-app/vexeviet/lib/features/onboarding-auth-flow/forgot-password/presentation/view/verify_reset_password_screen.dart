import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:pinput/pinput.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/verify_reset_code_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/presentation/bloc/forgot_password_bloc.dart';

class VerifyForgotPasswordScreen extends StatefulWidget {
  final String email;

  const VerifyForgotPasswordScreen({super.key, required this.email});

  @override
  State<VerifyForgotPasswordScreen> createState() =>
      _VerifyForgotPasswordScreenState();
}

class _VerifyForgotPasswordScreenState
    extends State<VerifyForgotPasswordScreen> {
  final _formKey = GlobalKey<FormState>();
  final _codeController = TextEditingController();
  final _focusNode = FocusNode();

  @override
  void dispose() {
    _codeController.dispose();
    _focusNode.dispose();
    super.dispose();
  }

  void _onVerify() {
    if (!_formKey.currentState!.validate()) return;

    final request = VerifyResetCodeRequest(code: _codeController.text);
    context.read<ForgotPasswordBloc>().add(
      VerifyResetCodeEvent(request: request),
    );
  }

  void _onVerifySuccess(ForgotPasswordState state) {
    if (state.verifyStatus == VerifyResetCodeStatus.success) {
      ToastHelper.showSuccessToast(context, context.tr('verify_success'));

      Navigator.pushNamed(
        context,
        AppRouter.resetPassword,
        arguments: state.verifyResponse.resetToken,
      );
    } else if (state.verifyStatus == VerifyResetCodeStatus.failure) {
      showDialog(
        context: context,
        builder: (_) => AppDialog(
          title: context.tr('verify_failed_title'),
          description: state.errorMessage,
          type: AppDialogType.error,
          cancelText: context.tr('retry'),
          onCancel: () => Navigator.pop(context),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    final defaultPinTheme = PinTheme(
      width: 56,
      height: 60,
      textStyle: context.textStyle20.copyWith(
        fontWeight: FontWeight.w600,
        color: colorScheme.onSurface,
      ),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: Colors.grey[300]!, width: 2),
      ),
    );

    final focusedPinTheme = defaultPinTheme.copyWith(
      decoration: BoxDecoration(
        color: colorScheme.primary.withValues(alpha: 0.05),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: colorScheme.primary, width: 2),
      ),
    );

    final submittedPinTheme = defaultPinTheme.copyWith(
      decoration: BoxDecoration(
        color: colorScheme.primary.withValues(alpha: 0.1),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: colorScheme.primary, width: 2),
      ),
    );

    final errorPinTheme = defaultPinTheme.copyWith(
      decoration: BoxDecoration(
        color: Colors.red.withValues(alpha: 0.05),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: Colors.red, width: 2),
      ),
    );

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        backgroundColor: colorScheme.surface,
        elevation: 0,
        title: Text(
          context.tr('verify_otp_title'),
          style: context.textStyle18.copyWith(
            fontWeight: FontWeight.w700,
            color: colorScheme.onSurface,
          ),
        ),
        centerTitle: true,
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 24),
          child: Form(
            key: _formKey,
            child: Column(
              children: [
                // Icon
                Container(
                  padding: const EdgeInsets.all(24),
                  decoration: BoxDecoration(
                    color: colorScheme.primary.withValues(alpha: 0.1),
                    shape: BoxShape.circle,
                  ),
                  child: Icon(
                    Icons.verified_user_outlined,
                    size: 80,
                    color: colorScheme.primary,
                  ),
                ),
                const SizedBox(height: 32),

                // Title
                Text(
                  context.tr('enter_otp_title'),
                  style: context.textStyle24.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 12),

                // Description
                Text(
                  context.tr('enter_otp_desc'),
                  style: context.textStyle14.copyWith(color: Colors.grey[600]),
                  textAlign: TextAlign.center,
                ),
                const SizedBox(height: 40),

                // Pinput OTP
                Pinput(
                  controller: _codeController,
                  focusNode: _focusNode,
                  length: 6,
                  defaultPinTheme: defaultPinTheme,
                  focusedPinTheme: focusedPinTheme,
                  submittedPinTheme: submittedPinTheme,
                  errorPinTheme: errorPinTheme,
                  pinputAutovalidateMode: PinputAutovalidateMode.onSubmit,
                  showCursor: true,
                  autofocus: true,
                  keyboardType: TextInputType.number,
                  hapticFeedbackType: HapticFeedbackType.lightImpact,
                  onCompleted: (pin) {
                    _onVerify();
                  },
                  validator: (value) {
                    if (value == null || value.isEmpty) {
                      return context.tr('otp_empty_error');
                    }
                    if (value.length != 6) {
                      return context.tr('otp_length_error');
                    }
                    return null;
                  },
                ),
                const SizedBox(height: 40),

                // Verify Button
                BlocConsumer<ForgotPasswordBloc, ForgotPasswordState>(
                  listenWhen: (prev, curr) =>
                      prev.verifyStatus != curr.verifyStatus,
                  listener: (__, state) => _onVerifySuccess(state),
                  buildWhen: (prev, curr) =>
                      prev.verifyStatus != curr.verifyStatus,
                  builder: (__, state) {
                    final isLoading =
                        state.verifyStatus == VerifyResetCodeStatus.loading;
                    return AppButton(
                      label: context.tr('verify_button'),
                      isLoading: isLoading,
                      onPressed: _onVerify,
                    );
                  },
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
