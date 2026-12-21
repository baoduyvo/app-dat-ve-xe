import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/models/shared/user_auth_response.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/model/request/update_profile_request.dart';
import 'package:vexeviet/features/customer-flow/profile/presentation/bloc/customer_profile_bloc.dart';

class EditProfileScreen extends StatefulWidget {
  final UserAuthResponse profile;

  const EditProfileScreen({super.key, required this.profile});

  @override
  State<EditProfileScreen> createState() => _EditProfileScreenState();
}

class _EditProfileScreenState extends State<EditProfileScreen> {
  final _formKey = GlobalKey<FormState>();
  final _fullNameController = TextEditingController();
  final _phoneController = TextEditingController();

  @override
  void initState() {
    super.initState();
    _loadProfile();
  }

  @override
  void dispose() {
    _fullNameController.dispose();
    _phoneController.dispose();
    super.dispose();
  }

  void _loadProfile() {
    _fullNameController.text = widget.profile.fullName ?? '';
    _phoneController.text = widget.profile.phoneNumber ?? '';
  }

  void _onSubmit() {
    if (!_formKey.currentState!.validate()) return;

    final request = UpdateProfileRequest(
      fullName: _fullNameController.text.trim(),
      phoneNumber: _phoneController.text.trim(),
    );

    context.read<CustomerProfileBloc>().add(UpdateProfileEvent(request));
  }

  void _listenUpdateStatus(CustomerProfileState state) {
    if (state.updateProfileStatus == UpdateProfileStatus.failure) {
      ToastHelper.showErrorToast(context, state.errorMessage);
      return;
    }

    if (state.updateProfileStatus == UpdateProfileStatus.success) {
      ToastHelper.showSuccessToast(context, 'Cập nhật thành công!');
      Navigator.pop(context, true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return AppScaffold(
      appBar: AppBar(
        title: Text(
          "Cập nhật hồ sơ",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      body: BlocListener<CustomerProfileBloc, CustomerProfileState>(
        listenWhen: (prev, curr) {
          return prev.updateProfileStatus != curr.updateProfileStatus;
        },
        listener: (__, state) => _listenUpdateStatus(state),
        child: SafeArea(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(20),
            child: Form(
              key: _formKey,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  AppTextField(
                    label: "Họ và tên",
                    controller: _fullNameController,
                    hintText: "Nhập họ và tên",
                    validator: (v) =>
                        v == null || v.isEmpty ? "Vui lòng nhập họ tên" : null,
                    prefixIcon: Icons.person_outline,
                  ),
                  const SizedBox(height: 16),
                  AppTextField(
                    label: "Số điện thoại",
                    controller: _phoneController,
                    hintText: "Nhập số điện thoại",
                    keyboardType: TextInputType.phone,
                    validator: (v) => v == null || v.length < 9
                        ? "Số điện thoại không hợp lệ"
                        : null,
                    prefixIcon: Icons.phone_outlined,
                  ),
                  const SizedBox(height: 32),
                  BlocBuilder<CustomerProfileBloc, CustomerProfileState>(
                    builder: (__, state) {
                      final isLoading =
                          state.updateProfileStatus ==
                          UpdateProfileStatus.loading;

                      return AppButton(
                        label: "Cập nhật",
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
