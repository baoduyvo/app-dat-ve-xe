import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:pinput/pinput.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/resend_otp_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/verify_email_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/presentation/bloc/register_bloc.dart';

class VerifyEmailScreen extends StatefulWidget {
  final String email;

  const VerifyEmailScreen({super.key, required this.email});

  @override
  State<VerifyEmailScreen> createState() => _VerifyEmailScreenState();
}

class _VerifyEmailScreenState extends State<VerifyEmailScreen> {
  final _formKey = GlobalKey<FormState>();
  final _otpController = TextEditingController();

  @override
  void dispose() {
    _otpController.dispose();
    super.dispose();
  }

  void _onVerify() {
    if (!_formKey.currentState!.validate()) return;

    final request = VerifyEmailRequest(otp: _otpController.text);
    context.read<RegisterBloc>().add(VerifyEmailEvent(request: request));
  }

  void _onVerifySuccess(RegisterState state) {
    if (state.verifyStatus == VerifyEmailStatus.success) {
      ToastHelper.showSuccessToast(context, context.tr("verify_email_success"));

      Navigator.pushNamedAndRemoveUntil(
        context,
        AppRouter.login,
        (route) => false,
      );
    } else if (state.verifyStatus == VerifyEmailStatus.failure) {
      showDialog(
        context: context,
        builder: (_) => AppDialog(
          title: context.tr("verify_email_failed_title"),
          description: state.errorMessage,
          type: AppDialogType.error,
          cancelText: context.tr("login_retry"),
          onCancel: () => Navigator.pop(context),
        ),
      );
    }
  }

  void _onResendOtp() {
    if (widget.email.isEmpty) {
      ToastHelper.showErrorToast(context, context.tr("verify_email_not_found"));
      return;
    }

    final request = ResendOtpRequest(email: widget.email);
    context.read<RegisterBloc>().add(ResendOtpEvent(request: request));
  }

  void _onResendSuccess(RegisterState state) {
    if (state.resendStatus == ResendOtpStatus.success) {
      ToastHelper.showSuccessToast(
        context,
        context.tr("verify_email_resend_success"),
      );
      _otpController.clear();
    } else if (state.resendStatus == ResendOtpStatus.failure) {
      ToastHelper.showErrorToast(
        context,
        context.tr("verify_email_resend_failed", namedArgs: {'error': state.errorMessage}),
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
        color: AppColor.darkText,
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

    return AppScaffold(
      appBar: AppBar(
        backgroundColor: colorScheme.surface,
        elevation: 0,
        title: Text(
          context.tr("verify_email_title"),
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
                Icon(
                  Icons.mark_email_read_outlined,
                  size: 100,
                  color: colorScheme.primary,
                ),
                const SizedBox(height: 24),
                Text(
                  context.tr("verify_email_enter_otp"),
                  style: context.textStyle20.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  context.tr("verify_email_enter_otp_description"),
                  style: context.textStyle14.copyWith(color: Colors.grey[600]),
                  textAlign: TextAlign.center,
                ),
                const SizedBox(height: 32),
                Pinput(
                  controller: _otpController,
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
                      return context.tr("verify_email_enter_otp_error");
                    }
                    if (value.length != 6) {
                      return context.tr("verify_email_enter_otp_error");
                    }
                    return null;
                  },
                ),
                const SizedBox(height: 32),
                BlocConsumer<RegisterBloc, RegisterState>(
                  listenWhen: (prev, curr) =>
                      prev.verifyStatus != curr.verifyStatus,
                  listener: (__, state) => _onVerifySuccess(state),
                  buildWhen: (prev, curr) =>
                      prev.verifyStatus != curr.verifyStatus,
                  builder: (__, state) {
                    final isLoading =
                        state.verifyStatus == VerifyEmailStatus.loading;

                    return AppButton(
                      label: context.tr("verify_email_button"),
                      isLoading: isLoading,
                      onPressed: _onVerify,
                    );
                  },
                ),

                const SizedBox(height: 16),

                BlocConsumer<RegisterBloc, RegisterState>(
                  listenWhen: (prev, curr) =>
                      prev.resendStatus != curr.resendStatus,
                  listener: (__, state) => _onResendSuccess(state),
                  buildWhen: (prev, curr) =>
                      prev.resendStatus != curr.resendStatus,
                  builder: (__, state) {
                    final isResending =
                        state.resendStatus == ResendOtpStatus.loading;

                    return Row(
                      mainAxisAlignment: MainAxisAlignment.center,
                      children: [
                        Text(
                          context.tr("verify_email_not_received"),
                          style: context.textStyle14.copyWith(
                            color: Colors.grey[600],
                          ),
                        ),
                        if (isResending)
                          Padding(
                            padding: const EdgeInsets.only(left: 8, top: 24),
                            child: SizedBox(
                              width: 16,
                              height: 16,
                              child: CircularProgressIndicator(
                                strokeWidth: 2,
                                color: colorScheme.primary,
                              ),
                            ),
                          )
                        else
                          TextButton(
                            onPressed: _onResendOtp,
                            child: Text(
                              context.tr("verify_email_resend"),
                              style: context.textStyle14.copyWith(
                                color: colorScheme.primary,
                                fontWeight: FontWeight.w600,
                              ),
                            ),
                          ),
                      ],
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
