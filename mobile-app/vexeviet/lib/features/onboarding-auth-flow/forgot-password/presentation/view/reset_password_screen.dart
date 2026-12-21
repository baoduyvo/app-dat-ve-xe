import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/helpers/validator_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/reset_password_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/presentation/bloc/forgot_password_bloc.dart';

class ResetPasswordScreen extends StatefulWidget {
  final String resetToken;

  const ResetPasswordScreen({super.key, required this.resetToken});

  @override
  State<ResetPasswordScreen> createState() => _ResetPasswordScreenState();
}

class _ResetPasswordScreenState extends State<ResetPasswordScreen> {
  final _formKey = GlobalKey<FormState>();
  final _newPasswordController = TextEditingController();
  final _confirmPasswordController = TextEditingController();

  @override
  void dispose() {
    _newPasswordController.dispose();
    _confirmPasswordController.dispose();
    super.dispose();
  }

  void _onSubmit() {
    if (!_formKey.currentState!.validate()) return;

    final resetToken = widget.resetToken;

    if (resetToken.isEmpty) {
      ToastHelper.showErrorToast(context, context.tr('reset_password_invalid_token'));
      return;
    }

    final request = ResetPasswordRequest(
      resetToken: resetToken,
      newPassword: _newPasswordController.text,
      confirmNewPassword: _confirmPasswordController.text,
    );

    context.read<ForgotPasswordBloc>().add(
      ResetPasswordEvent(request: request),
    );
  }

  void _onResetPasswordSuccess(ForgotPasswordState state) {
    if (state.resetStatus == ResetPasswordStatus.success) {
      showDialog(
        context: context,
        barrierDismissible: false,
        builder: (_) => AppDialog(
          title: context.tr('reset_password_success_title'),
          description: context.tr('reset_password_success_description'),
          type: AppDialogType.success,
          confirmText: context.tr('common_login'),
          onConfirm: () {
            Navigator.pushNamedAndRemoveUntil(
              context,
              AppRouter.login,
              (route) => false,
            );
          },
        ),
      );
    } else if (state.resetStatus == ResetPasswordStatus.failure) {
      showDialog(
        context: context,
        builder: (_) => AppDialog(
          title: context.tr('reset_password_failed_title'),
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
          context.tr('reset_password_title'),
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
                    Icons.lock_open_outlined,
                    size: 80,
                    color: colorScheme.primary,
                  ),
                ),

                const SizedBox(height: 32),

                Text(
                  context.tr('reset_password_create_new'),
                  style: context.textStyle24.copyWith(
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 12),

                Text(
                  context.tr('reset_password_rule'),
                  style: context.textStyle14.copyWith(color: Colors.grey[600]),
                  textAlign: TextAlign.center,
                ),

                const SizedBox(height: 32),

                AppTextField(
                  label: context.tr('reset_password_new_password'),
                  hintText: "••••••••",
                  isPassword: true,
                  controller: _newPasswordController,
                  prefixIcon: Icons.lock_outline,
                  validator: (v) {
                    if (v == null || v.isEmpty) {
                      return context.tr('reset_password_new_password_error');
                    }
                    if (!ValidatorHelper.isPasswordValid(v)) {
                      return context.tr('password_rule');
                    }
                    return null;
                  },
                ),

                const SizedBox(height: 20),

                AppTextField(
                  label: context.tr('reset_password_confirm_password'),
                  hintText: "••••••••",
                  isPassword: true,
                  controller: _confirmPasswordController,
                  prefixIcon: Icons.lock_outline,
                  validator: (v) {
                    if (v == null || v.isEmpty) {
                      return context.tr('reset_password_confirm_password_error');
                    }
                    if (v != _newPasswordController.text) {
                      return context.tr('reset_password_confirm_password_rule');
                    }
                    return null;
                  },
                ),

                const SizedBox(height: 32),

                BlocConsumer<ForgotPasswordBloc, ForgotPasswordState>(
                  listenWhen: (prev, curr) =>
                      prev.resetStatus != curr.resetStatus,
                  listener: (__, state) => _onResetPasswordSuccess(state),
                  buildWhen: (prev, curr) =>
                      prev.resetStatus != curr.resetStatus,
                  builder: (__, state) {
                    final isLoading =
                        state.resetStatus == ResetPasswordStatus.loading;
                    return AppButton(
                      label: context.tr('reset_password_button'),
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
