import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/forgot_password_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/presentation/bloc/forgot_password_bloc.dart';

class ForgotPasswordScreen extends StatefulWidget {
  const ForgotPasswordScreen({super.key});

  @override
  State<ForgotPasswordScreen> createState() => _ForgotPasswordScreenState();
}

class _ForgotPasswordScreenState extends State<ForgotPasswordScreen> {
  final _formKey = GlobalKey<FormState>();
  final _emailController = TextEditingController();

  @override
  void dispose() {
    _emailController.dispose();
    super.dispose();
  }

  void _onSubmit() {
    if (!_formKey.currentState!.validate()) return;

    final request = ForgotPasswordRequest(email: _emailController.text);
    context.read<ForgotPasswordBloc>().add(
      ForgotPasswordSubmitEvent(request: request),
    );
  }

  void _onForgotPasswordSuccess(ForgotPasswordState state) {
    if (state.forgotStatus == ForgotPasswordStatus.success) {
      ToastHelper.showSuccessToast(
        context,
        context.tr('forgot_password_otp_sent'),
      );

      Navigator.pushNamed(
        context,
        AppRouter.verifyResetPassword,
        arguments: _emailController.text,
      );
    } else if (state.forgotStatus == ForgotPasswordStatus.failure) {
      showDialog(
        context: context,
        builder: (_) => AppDialog(
          title: context.tr('forgot_password_failed_title'),
          description: state.errorMessage,
          type: AppDialogType.error,
          cancelText: context.tr('common_retry'),
          onCancel: () => Navigator.pop(context),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        backgroundColor: colorScheme.surface,
        elevation: 0,
        title: Text(
          context.tr('forgot_password_title'),
          style: context.textStyle18.copyWith(
            fontWeight: FontWeight.w700,
            color: colorScheme.onSurface,
          ),
        ),
        centerTitle: true,
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 36),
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
                    Icons.lock_reset_outlined,
                    size: 80,
                    color: colorScheme.primary,
                  ),
                ),

                const SizedBox(height: 32),

                Text(
                  context.tr('forgot_password_description'),
                  textAlign: TextAlign.center,
                  style: context.textStyle14.copyWith(
                    color: colorScheme.onSurface.withValues(alpha: 0.7),
                    height: 1.5,
                  ),
                ),

                const SizedBox(height: 32),

                AppTextField(
                  label: context.tr('common_email'),
                  hintText: context.tr('common_email_hint'),
                  controller: _emailController,
                  keyboardType: TextInputType.emailAddress,
                  prefixIcon: Icons.email_outlined,
                  validator: (v) {
                    if (v == null || v.isEmpty) return context.tr('common_email_required');
                    if (!v.contains("@")) return context.tr('common_email_invalid');
                    return null;
                  },
                ),

                const SizedBox(height: 32),

                BlocConsumer<ForgotPasswordBloc, ForgotPasswordState>(
                  listenWhen: (prev, curr) =>
                      prev.forgotStatus != curr.forgotStatus,
                  listener: (__, state) => _onForgotPasswordSuccess(state),
                  buildWhen: (prev, curr) =>
                      prev.forgotStatus != curr.forgotStatus,
                  builder: (__, state) {
                    final isLoading =
                        state.forgotStatus == ForgotPasswordStatus.loading;
                    return AppButton(
                      label: context.tr('common_send_otp'),
                      isLoading: isLoading,
                      onPressed: _onSubmit,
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
