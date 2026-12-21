import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/blocs/auth/auth_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/presentation/bloc/login_bloc.dart';

class GoogleSignInButton extends StatefulWidget {
  const GoogleSignInButton({super.key});

  @override
  State<GoogleSignInButton> createState() => _GoogleSignInButtonState();
}

class _GoogleSignInButtonState extends State<GoogleSignInButton> {
  void _onLoginGoogleSuccess(LoginState state) {
    if (state.loginGoogleStatus == LoginGoogleStatus.success) {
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
    } else {
      showDialog(
        context: context,
        builder: (_) => AppDialog(
          title: "Đăng nhập thất bại",
          description: state.errorMessage,
          type: AppDialogType.error,
          cancelText: "Thử lại",
          onCancel: () => Navigator.pop(context),
        ),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return BlocConsumer<LoginBloc, LoginState>(
      listenWhen: (prev, curr) =>
          prev.loginGoogleStatus == LoginGoogleStatus.loading &&
          prev.loginGoogleStatus != curr.loginGoogleStatus,
      listener: (__, state) => _onLoginGoogleSuccess(state),
      buildWhen: (prev, curr) =>
          prev.loginGoogleStatus == LoginGoogleStatus.loading &&
          prev.loginGoogleStatus != curr.loginGoogleStatus,
      builder: (__, state) {
        final isLoading = state.loginGoogleStatus == LoginGoogleStatus.loading;

        return Column(
          children: [
            _OrDivider(),
            const SizedBox(height: 20),
            OutlinedButton.icon(
              onPressed: () {
                context.read<LoginBloc>().add(LoginWithGoogleEvent());
              },
              icon: Image.asset(
                "assets/images/google_logo.png",
                width: 20,
                height: 20,
              ),
              label: isLoading
                  ? const SizedBox(
                      width: 20,
                      height: 20,
                      child: CircularProgressIndicator(),
                    )
                  : const Text("Đăng nhập với Google"),
              style: OutlinedButton.styleFrom(
                side: BorderSide(color: Colors.grey.shade400),
                padding: const EdgeInsets.symmetric(vertical: 14),
                fixedSize: Size.fromWidth(MediaQuery.of(context).size.width),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
              ),
            ),
          ],
        );
      },
    );
  }
}

class _OrDivider extends StatelessWidget {
  const _OrDivider();

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Row(
      children: [
        Expanded(
          child: Divider(
            color: colorScheme.outline.withValues(alpha: 0.2),
            thickness: 1,
          ),
        ),
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: Text(
            'HOẶC',
            style: context.textStyle12.copyWith(
              color: colorScheme.onSurface.withValues(alpha: 0.5),
              fontWeight: FontWeight.w600,
              letterSpacing: 1.2,
            ),
          ),
        ),
        Expanded(
          child: Divider(
            color: colorScheme.outline.withValues(alpha: 0.2),
            thickness: 1,
          ),
        ),
      ],
    );
  }
}
