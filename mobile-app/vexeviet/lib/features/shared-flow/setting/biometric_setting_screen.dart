import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/blocs/auth/auth_bloc.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';

class BiometricSettingScreen extends StatelessWidget {
  const BiometricSettingScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return AppScaffold(
      appBar: AppBar(
        title: Text(
          "Sinh trắc học",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
      ),
      body: BlocBuilder<AuthBloc, AuthState>(
        buildWhen: (p, c) =>
            p.isBiometricEnabled != c.isBiometricEnabled ||
            p.isBiometricSupported != c.isBiometricSupported,
        builder: (__, state) {
          if (!state.isBiometricSupported) {
            return _buildNotSupported(context);
          }

          return ListView(
            padding: const EdgeInsets.all(16),
            children: [
              _buildBiometricToggle(context, state),
              const SizedBox(height: 12),
              _buildBiometricHint(state),
            ],
          );
        },
      ),
    );
  }

  Widget _buildBiometricToggle(BuildContext context, AuthState state) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(14),
        boxShadow: [
          BoxShadow(color: Colors.black.withValues(alpha: 0.05), blurRadius: 6),
        ],
      ),
      child: Row(
        spacing: 12,
        children: [
          const Icon(Icons.fingerprint, size: 26),
          Expanded(
            child: Text(
              "Đăng nhập bằng sinh trắc học",
              style: Theme.of(
                context,
              ).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w600),
            ),
          ),
          Switch(
            value: state.isBiometricEnabled,
            onChanged: (value) {
              if (value) {
                _showEnableHint(context);
              } else {
                context.read<AuthBloc>().add(const DisableBiometricEvent());
              }
            },
          ),
        ],
      ),
    );
  }

  Widget _buildBiometricHint(AuthState state) {
    return Text(
      state.isBiometricEnabled
          ? "Sinh trắc học đang bật cho tài khoản này."
          : "Bật sinh trắc học để đăng nhập nhanh hơn ở lần sau.",
      style: const TextStyle(color: Colors.grey),
    );
  }

  Widget _buildNotSupported(BuildContext context) {
    return Center(
      child: Text(
        "Thiết bị của bạn không hỗ trợ sinh trắc học.",
        style: context.textStyle14,
      ),
    );
  }

  void _showEnableHint(BuildContext context) {
    ToastHelper.showInfoToast(
      context,
      "Sinh trắc học sẽ được bật sau lần đăng nhập thành công tiếp theo.",
    );
  }
}
