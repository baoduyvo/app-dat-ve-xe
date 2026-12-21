import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/helpers/validator_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/model/request/change_password_request.dart';
import 'package:vexeviet/features/customer-flow/profile/presentation/bloc/customer_profile_bloc.dart';

class ChangePasswordScreen extends StatefulWidget {
  const ChangePasswordScreen({super.key});

  @override
  State<ChangePasswordScreen> createState() => _ChangePasswordScreenState();
}

class _ChangePasswordScreenState extends State<ChangePasswordScreen> {
  final _formKey = GlobalKey<FormState>();
  final _currentPasswordController = TextEditingController();
  final _newPasswordController = TextEditingController();
  final _confirmPasswordController = TextEditingController();

  @override
  void dispose() {
    _currentPasswordController.dispose();
    _newPasswordController.dispose();
    _confirmPasswordController.dispose();
    super.dispose();
  }

  void _onSubmit() {
    if (!_formKey.currentState!.validate()) return;

    final request = ChangePasswordRequest(
      oldPassword: _currentPasswordController.text,
      newPassword: _newPasswordController.text,
      confirmPassword: _confirmPasswordController.text,
    );

    context.read<CustomerProfileBloc>().add(ChangePasswordEvent(request));
  }

  void _listenChangePasswordStatus(CustomerProfileState state) {
    if (state.changePasswordStatus == ChangePasswordStatus.failure) {
      ToastHelper.showErrorToast(context, state.errorMessage);
      return;
    }

    if (state.changePasswordStatus == ChangePasswordStatus.success) {
      ToastHelper.showSuccessToast(context, 'Đổi mật khẩu thành công!');
      Navigator.pop(context);
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return AppScaffold(
      appBar: AppBar(
        title: Text(
          "Đổi mật khẩu",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      body: BlocListener<CustomerProfileBloc, CustomerProfileState>(
        listenWhen: (prev, curr) {
          return prev.changePasswordStatus != curr.changePasswordStatus;
        },
        listener: (__, state) => _listenChangePasswordStatus(state),
        child: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(20),
            child: Form(
              key: _formKey,
              child: Column(
                children: [
                  AppTextField(
                    label: "Mật khẩu hiện tại",
                    controller: _currentPasswordController,
                    hintText: "Nhập mật khẩu hiện tại",
                    isPassword: true,
                    validator: (v) => v == null || v.isEmpty
                        ? "Vui lòng nhập mật khẩu hiện tại"
                        : null,
                    prefixIcon: Icons.lock_outline,
                  ),
                  const SizedBox(height: 16),
                  AppTextField(
                    label: "Mật khẩu mới",
                    controller: _newPasswordController,
                    hintText: "Nhập mật khẩu mới",
                    isPassword: true,
                    validator: (v) {
                      if (v == null || v.isEmpty) {
                        return "Vui lòng nhập mật khẩu mới";
                      }
                      if (!ValidatorHelper.isPasswordValid(v)) {
                        return "Tối thiểu 8 ký tự, có chữ hoa, chữ thường và số";
                      }
                      return null;
                    },
                    prefixIcon: Icons.lock_outline,
                  ),
                  const SizedBox(height: 16),
                  AppTextField(
                    label: "Xác nhận mật khẩu mới",
                    controller: _confirmPasswordController,
                    hintText: "Nhập lại mật khẩu mới",
                    isPassword: true,
                    validator: (v) {
                      if (v == null || v.isEmpty) {
                        return "Vui lòng xác nhận mật khẩu";
                      }
                      if (v != _newPasswordController.text) {
                        return "Mật khẩu không khớp";
                      }
                      return null;
                    },
                    prefixIcon: Icons.lock_outline,
                  ),
                  const SizedBox(height: 32),
                  BlocBuilder<CustomerProfileBloc, CustomerProfileState>(
                    builder: (__, state) {
                      final isLoading = state.changePasswordStatus ==
                          ChangePasswordStatus.loading;

                      return AppButton(
                        label: "Đổi mật khẩu",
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
      ),
    );
  }
}