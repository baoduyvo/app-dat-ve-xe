import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:image_picker/image_picker.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/models/shared/user_auth_response.dart';
import 'package:vexeviet/common/widgets/app_image.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/features/customer-flow/profile/presentation/bloc/customer_profile_bloc.dart';

class UpdateAvatarScreen extends StatefulWidget {
  final UserAuthResponse profile;

  const UpdateAvatarScreen({super.key, required this.profile});

  @override
  State<UpdateAvatarScreen> createState() => _UpdateAvatarScreenState();
}

class _UpdateAvatarScreenState extends State<UpdateAvatarScreen> {
  File? _selectedImage;
  final ImagePicker _picker = ImagePicker();

  Future<void> _pickImage(ImageSource source) async {
    try {
      final XFile? image = await _picker.pickImage(
        source: source,
        maxWidth: 1024,
        maxHeight: 1024,
        imageQuality: 85,
      );

      if (image != null) {
        setState(() {
          _selectedImage = File(image.path);
        });
      }
    } catch (e) {
      if (!mounted) return;
      ToastHelper.showErrorToast(context, 'Lỗi khi chọn ảnh: $e');
    }
  }

  void _showImageSourceDialog() {
    showModalBottomSheet(
      context: context,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      builder: (context) => SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text(
                "Chọn ảnh từ",
                style: context.textStyle18.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 20),
              ListTile(
                leading: const Icon(Icons.camera_alt, color: Colors.blue),
                title: const Text("Máy ảnh"),
                onTap: () {
                  Navigator.pop(context);
                  _pickImage(ImageSource.camera);
                },
              ),
              ListTile(
                leading: const Icon(Icons.photo_library, color: Colors.green),
                title: const Text("Thư viện ảnh"),
                onTap: () {
                  Navigator.pop(context);
                  _pickImage(ImageSource.gallery);
                },
              ),
            ],
          ),
        ),
      ),
    );
  }

  void _onSubmit() {
    if (_selectedImage == null) {
      ToastHelper.showErrorToast(context, 'Vui lòng chọn ảnh');
      return;
    }

    context.read<CustomerProfileBloc>().add(UpdateAvatarEvent(_selectedImage!));
  }

  void _listenUpdateAvatarStatus(CustomerProfileState state) {
    if (state.updateAvatarStatus == UpdateAvatarStatus.failure) {
      ToastHelper.showErrorToast(context, state.errorMessage);
      return;
    }

    if (state.updateAvatarStatus == UpdateAvatarStatus.success) {
      ToastHelper.showSuccessToast(
        context,
        'Cập nhật ảnh đại diện thành công!',
      );
      Navigator.pop(context, true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final profile = context.read<CustomerProfileBloc>().state.profile;

    return AppScaffold(
      appBar: AppBar(
        title: Text(
          "Cập nhật ảnh đại diện",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      body: BlocListener<CustomerProfileBloc, CustomerProfileState>(
        listenWhen: (prev, curr) {
          return prev.updateAvatarStatus != curr.updateAvatarStatus;
        },
        listener: (__, state) => _listenUpdateAvatarStatus(state),
        child: SafeArea(
          child: Padding(
            padding: const EdgeInsets.all(20),
            child: Column(
              children: [
                const SizedBox(height: 40),

                // Avatar preview
                Center(
                  child: Stack(
                    children: [
                      Container(
                        width: 200,
                        height: 200,
                        decoration: BoxDecoration(
                          shape: BoxShape.circle,
                          border: Border.all(
                            color: colorScheme.primary,
                            width: 3,
                          ),
                        ),
                        child: ClipOval(
                          child: _selectedImage != null
                              ? Image.file(_selectedImage!, fit: BoxFit.cover)
                              : AppImage.avatar(profile.avatarUrl, size: 200),
                        ),
                      ),
                      Positioned(
                        bottom: 0,
                        right: 0,
                        child: GestureDetector(
                          onTap: _showImageSourceDialog,
                          child: Container(
                            padding: const EdgeInsets.all(12),
                            decoration: BoxDecoration(
                              color: colorScheme.primary,
                              shape: BoxShape.circle,
                              border: Border.all(color: Colors.white, width: 3),
                            ),
                            child: const Icon(
                              Icons.camera_alt,
                              size: 24,
                              color: Colors.white,
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),

                const SizedBox(height: 40),

                // Select image button
                if (_selectedImage == null)
                  AppButton(
                    label: "Chọn ảnh",
                    type: AppButtonType.outline,
                    onPressed: _showImageSourceDialog,
                    icon: Icons.add_photo_alternate,
                  ),

                const Spacer(),

                // Submit button
                BlocBuilder<CustomerProfileBloc, CustomerProfileState>(
                  builder: (__, state) {
                    final isLoading =
                        state.updateAvatarStatus == UpdateAvatarStatus.loading;

                    return AppButton(
                      label: "Cập nhật",
                      isLoading: isLoading,
                      onPressed: _selectedImage != null ? _onSubmit : null,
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
