import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/blocs/auth/auth_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/presentation/bloc/login_bloc.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/presentation/widget/biometric_setup_dialog.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/presentation/widget/google_sign_in_button.dart';

class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _formKey = GlobalKey<FormState>();
  final _emailController = TextEditingController();
  final _passwordController = TextEditingController();

  @override
  void initState() {
    super.initState();
    // Check biometric availability on init
    context.read<LoginBloc>().add(CheckBiometricAvailabilityEvent());
  }

  @override
  void dispose() {
    _emailController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  Future<void> _onLogin() async {
    if (!_formKey.currentState!.validate()) return;

    final request = LoginRequest(
      email: _emailController.text,
      password: _passwordController.text,
    );
    context.read<LoginBloc>().add(LoginWithEmailEvent(request: request));
  }

  Future<void> _loginWithBiometric() async {
    context.read<LoginBloc>().add(LoginWithBiometricEvent());
  }

  void _onLoginSuccess(LoginState state) {
    if (state.loginSuccess) {
      // Check if should show biometric setup
      if (state.shouldShowBiometricSetup &&
          state.pendingBiometricEmail != null &&
          state.pendingBiometricPassword != null) {
        _showBiometricSetupDialog(state);
      } else {
        _navigateToMain(state);
      }
    } else {
      showDialog(
        context: context,
        builder: (_) => AppDialog(
          title: context.tr("login_failed_title"),
          description: state.errorMessage,
          type: AppDialogType.error,
          cancelText: context.tr("login_retry"),
          onCancel: () => Navigator.pop(context),
        ),
      );
    }
  }

  Future<void> _showBiometricSetupDialog(LoginState state) async {
    final result = await showBiometricSetupDialog(context);

    if (result == true) {
      // User wants to enable biometric
      if (!mounted) return;
      context.read<LoginBloc>().add(
        EnableBiometricEvent(
          email: state.pendingBiometricEmail!,
          password: state.pendingBiometricPassword!,
        ),
      );
    } else {
      // User dismissed, navigate to main
      if (!mounted) return;
      _navigateToMain(state);
    }
  }

  void _navigateToMain(LoginState state) {
    context.read<AuthBloc>().add(
      FetchDataEvent(
        isBiometricEnabled: state.isBiometricEnabled,
        isBiometricSupported: state.isBiometricSupported,
      ),
    );
    Navigator.pushReplacementNamed(
      context,
      AppRouter.mainNavigation,
      arguments: state.loginResponse.user.role,
    );
  }

  void _onEnableBiometricResult(LoginState state) {
    if (state.enableBiometricStatus == EnableBiometricStatus.success) {
      ToastHelper.showSuccessToast(
        context,
        context.tr("login_biometric_enabled_success"),
      );
      _navigateToMain(state);
    } else if (state.enableBiometricStatus == EnableBiometricStatus.failure) {
      ToastHelper.showErrorToast(context, state.errorMessage);
      _navigateToMain(state);
    }
  }

  void _onBiometricLoginFailed(LoginState state) {
    if (state.biometricLoginStatus == BiometricLoginStatus.success) {
      _navigateToMain(state);
      return;
    }

    if (state.biometricLoginStatus == BiometricLoginStatus.failure) {
      showDialog(
        context: context,
        builder: (_) => AppDialog(
          title: context.tr("login_failed_title"),
          description: state.errorMessage,
          type: AppDialogType.error,
          cancelText: context.tr("login_retry"),
          onCancel: () => Navigator.pop(context),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 36),
          child: Form(
            key: _formKey,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                // Logo / Header
                Center(
                  child: Column(
                    children: [
                      Container(
                        height: 84,
                        width: 84,
                        decoration: BoxDecoration(
                          color: colorScheme.primary.withValues(alpha: 0.1),
                          borderRadius: BorderRadius.circular(20),
                        ),
                        child: Icon(
                          Icons.directions_bus_rounded,
                          color: colorScheme.primary,
                          size: 46,
                        ),
                      ),
                      const SizedBox(height: 20),
                      Text(
                        context.tr("login_welcome_title"),
                        style: context.textStyle20.copyWith(
                          fontWeight: FontWeight.w700,
                          color: colorScheme.primary,
                        ),
                        textAlign: TextAlign.center,
                      ),
                      const SizedBox(height: 8),
                      Text(
                        context.tr("login_welcome_subtitle"),
                        style: context.textStyle14.copyWith(
                          color: colorScheme.onSurface.withValues(alpha: 0.6),
                        ),
                        textAlign: TextAlign.center,
                      ),
                    ],
                  ),
                ),

                const SizedBox(height: 40),

                // Email Field
                AppTextField(
                  label: context.tr("login_email"),
                  hintText: context.tr("login_email_hint"),
                  keyboardType: TextInputType.emailAddress,
                  controller: _emailController,
                  validator: (v) {
                    if (v == null || v.isEmpty) return context.tr("login_email_required");
                    if (!v.contains("@")) return context.tr("login_email_invalid");
                    return null;
                  },
                  prefixIcon: Icons.email_outlined,
                ),

                const SizedBox(height: 20),

                // Password Field
                AppTextField(
                  label: context.tr("login_password"),
                  hintText: '••••••••',
                  isPassword: true,
                  controller: _passwordController,
                  validator: (v) {
                    if (v == null || v.isEmpty) return context.tr("login_password_required");
                    if (v.length < 6) return context.tr("login_password_min_length");
                    return null;
                  },
                  prefixIcon: Icons.lock_outline,
                ),

                const SizedBox(height: 16),

                // Forgot Password
                Align(
                  alignment: Alignment.centerRight,
                  child: TextButton(
                    onPressed: () =>
                        Navigator.pushNamed(context, AppRouter.forgotPassword),
                    child: Text(
                      context.tr("login_forgot_password"),
                      style: context.textStyle14.copyWith(
                        color: colorScheme.primary,
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                ),

                const SizedBox(height: 16),

                // Login Button with Biometric
                MultiBlocListener(
                  listeners: [
                    BlocListener<LoginBloc, LoginState>(
                      listenWhen: (prev, curr) =>
                          prev.isLoading && !curr.isLoading,
                      listener: (__, state) => _onLoginSuccess(state),
                    ),
                    BlocListener<LoginBloc, LoginState>(
                      listenWhen: (prev, curr) =>
                          prev.biometricLoginStatus ==
                              BiometricLoginStatus.loading &&
                          (prev.biometricLoginStatus !=
                              curr.biometricLoginStatus),
                      listener: (__, state) => _onBiometricLoginFailed(state),
                    ),
                    BlocListener<LoginBloc, LoginState>(
                      listenWhen: (prev, curr) =>
                          prev.enableBiometricStatus ==
                              EnableBiometricStatus.loading &&
                          (prev.enableBiometricStatus !=
                              curr.enableBiometricStatus),
                      listener: (__, state) => _onEnableBiometricResult(state),
                    ),
                  ],
                  child: BlocBuilder<LoginBloc, LoginState>(
                    buildWhen: (prev, curr) =>
                        prev.isLoading != curr.isLoading ||
                        prev.biometricLoginStatus !=
                            curr.biometricLoginStatus ||
                        prev.isBiometricEnabled != curr.isBiometricEnabled ||
                        prev.isBiometricSupported != curr.isBiometricSupported,
                    builder: (__, state) {
                      return Row(
                        spacing: 12,
                        children: [
                          Expanded(
                            child: AppButton(
                              label: context.tr("login_button"),
                              isLoading: state.isLoading,
                              onPressed: _onLogin,
                              type: AppButtonType.primary,
                            ),
                          ),
                          // Biometric Button
                          _buildBiometricButton(
                            colorScheme: colorScheme,
                            isEnabled: state.isBiometricEnabled,
                            isSupported: state.isBiometricSupported,
                            isLoading:
                                state.biometricLoginStatus ==
                                BiometricLoginStatus.loading,
                          ),
                        ],
                      );
                    },
                  ),
                ),

                const SizedBox(height: 24),

                // Google Sign In Button
                const GoogleSignInButton(),

                const SizedBox(height: 32),

                // Register link
                Row(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Text(
                      context.tr("login_no_account"),
                      style: context.textStyle14.copyWith(
                        color: colorScheme.onSurface.withValues(alpha: 0.7),
                      ),
                    ),
                    TextButton(
                      onPressed: () =>
                          Navigator.pushNamed(context, AppRouter.register),
                      child: Text(
                        context.tr("login_register_now"),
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

  Widget _buildBiometricButton({
    required ColorScheme colorScheme,
    required bool isEnabled,
    required bool isSupported,
    required bool isLoading,
  }) {
    // Don't show if not supported
    if (!isSupported) return const SizedBox.shrink();

    final opacity = isEnabled ? 1.0 : 0.4;

    return Opacity(
      opacity: opacity,
      child: InkWell(
        onTap: _loginWithBiometric,
        child: Container(
          height: 48,
          width: 48,
          decoration: BoxDecoration(
            color: colorScheme.primary.withValues(alpha: 0.1),
            borderRadius: BorderRadius.circular(12),
          ),
          child: isLoading
              ? Padding(
                  padding: const EdgeInsets.all(12),
                  child: CircularProgressIndicator(
                    strokeWidth: 2,
                    color: colorScheme.error,
                  ),
                )
              : Icon(Icons.fingerprint, color: colorScheme.error, size: 24),
        ),
      ),
    );
  }
}
