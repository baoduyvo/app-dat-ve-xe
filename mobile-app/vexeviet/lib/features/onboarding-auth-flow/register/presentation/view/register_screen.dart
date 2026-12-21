import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/validator_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/register_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/presentation/bloc/register_bloc.dart';

class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key});

  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

class _RegisterScreenState extends State<RegisterScreen> {
  final _formKey = GlobalKey<FormState>();
  final _emailController = TextEditingController();
  final _passwordController = TextEditingController();
  final _confirmController = TextEditingController();
  final _fullNameController = TextEditingController();
  final _phoneController = TextEditingController();

  @override
  void dispose() {
    _emailController.dispose();
    _passwordController.dispose();
    _confirmController.dispose();
    _fullNameController.dispose();
    _phoneController.dispose();
    super.dispose();
  }

  void _onRegister() {
    if (!_formKey.currentState!.validate()) return;
    final request = RegisterRequest(
      email: _emailController.text,
      password: _passwordController.text,
      confirmPassword: _confirmController.text,
      fullName: _fullNameController.text,
      phoneNumber: _phoneController.text,
    );
    context.read<RegisterBloc>().add(RegisterSubmitEvent(request: request));
  }

  void _onRegisterSuccess(RegisterState state) {
    if (state.registerSuccess) {
      Navigator.pushNamed(
        context,
        AppRouter.verifyEmail,
        arguments: _emailController.text,
      );
    } else {
      showDialog(
        context: context,
        builder: (_) => AppDialog(
          title: context.tr("register_failed_title"),
          description: state.errorMessage,
          type: AppDialogType.error,
          cancelText: context.tr("register_retry"),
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
          context.tr("register_title"),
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
                const SizedBox(height: 16),
                AppTextField(
                  label: context.tr("register_email"),
                  hintText: context.tr("register_email_hint"),
                  controller: _emailController,
                  keyboardType: TextInputType.emailAddress,
                  prefixIcon: Icons.email_outlined,
                  validator: (v) {
                    if (v == null || v.isEmpty) return context.tr("register_email_required");
                    if (!v.contains("@")) return context.tr("register_email_invalid");
                    return null;
                  },
                ),
                const SizedBox(height: 20),
                AppTextField(
                  label: context.tr("register_password"),
                  hintText: "••••••••",
                  isPassword: true,
                  controller: _passwordController,
                  prefixIcon: Icons.lock_outline,
                  validator: (v) {
                    if (v == null || v.isEmpty) return context.tr("register_password_required");
                    if (!ValidatorHelper.isPasswordValid(v)) return context.tr("password_rule");
                    return null;
                  },
                ),
                const SizedBox(height: 20),
                AppTextField(
                  label: context.tr("register_confirm_password"),
                  hintText: context.tr("register_confirm_password_hint"),
                  isPassword: true,
                  controller: _confirmController,
                  prefixIcon: Icons.lock_outline,
                  validator: (v) {
                    if (v != _passwordController.text) {
                      return context.tr("register_confirm_password_not_match");
                    }
                    return null;
                  },
                ),
                AppTextField(
                  label: context.tr("register_full_name"),
                  hintText: context.tr("register_full_name_hint"),
                  controller: _fullNameController,
                  prefixIcon: Icons.person_outline,
                  validator: (v) {
                    if (v == null || v.isEmpty) return context.tr("register_full_name_required");
                    return null;
                  },
                ),
                const SizedBox(height: 20),
                AppTextField(
                  label: context.tr("register_phone"),
                  hintText: "0123456789",
                  controller: _phoneController,
                  prefixIcon: Icons.phone_outlined,
                  validator: (v) {
                    if (v == null || v.isEmpty) {
                      return context.tr("register_phone_required");
                    }
                    if (!ValidatorHelper.isPhoneNumberValid(v)) {
                      return context.tr("phone_rule");
                    }
                    return null;
                  },
                ),

                const SizedBox(height: 32),

                BlocConsumer<RegisterBloc, RegisterState>(
                  listenWhen: (prev, curr) => prev.isLoading && !curr.isLoading,
                  listener: (__, state) => _onRegisterSuccess(state),
                  buildWhen: (prev, curr) => prev.isLoading != curr.isLoading,
                  builder: (__, state) {
                    return AppButton(
                      label: context.tr("register_button"),
                      isLoading: state.isLoading,
                      onPressed: _onRegister,
                    );
                  },
                ),

                const SizedBox(height: 16),

                Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Text(
                      context.tr("register_have_account"),
                      style: context.textStyle14.copyWith(
                        color: colorScheme.onSurface.withValues(alpha: 0.7),
                      ),
                    ),
                    TextButton(
                      onPressed: () => Navigator.pushReplacementNamed(
                        context,
                        AppRouter.login,
                      ),
                      child: Text(
                        context.tr("register_login_now"),
                        style: context.textStyle14.copyWith(
                          color: colorScheme.primary,
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
