import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';

class AdminUserFormScreen extends StatefulWidget {
  final Map<String, dynamic>? user;

  const AdminUserFormScreen({super.key, this.user});

  @override
  State<AdminUserFormScreen> createState() => _AdminUserFormScreenState();
}

class _AdminUserFormScreenState extends State<AdminUserFormScreen> {
  final _formKey = GlobalKey<FormState>();
  final _nameCtrl = TextEditingController();
  final _emailCtrl = TextEditingController();
  final _passwordCtrl = TextEditingController();

  String _selectedRole = "Customer";
  bool _isActive = true;

  @override
  void initState() {
    super.initState();
    if (widget.user != null) {
      _nameCtrl.text = widget.user!["name"];
      _emailCtrl.text = widget.user!["email"];
      _selectedRole = widget.user!["role"];
      _isActive = widget.user!["status"] == "Active";
    }
  }

  void _onSave() {
    if (!_formKey.currentState!.validate()) return;

    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Xác nhận lưu",
        description: widget.user == null
            ? "Bạn có chắc muốn tạo người dùng mới không?"
            : "Bạn có chắc muốn cập nhật thông tin người dùng này không?",
        type: AppDialogType.info,
        confirmText: "Xác nhận",
        cancelText: "Hủy",
        onConfirm: () {
          Navigator.pop(context);
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text(
                widget.user == null
                    ? "Tạo người dùng thành công!"
                    : "Cập nhật người dùng thành công!",
              ),
            ),
          );
          Navigator.pop(context);
        },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final isEdit = widget.user != null;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          isEdit ? "Chỉnh sửa người dùng" : "Tạo người dùng mới",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        backgroundColor: colorScheme.surface,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        centerTitle: true,
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: AppCard(
            padding: const EdgeInsets.all(20),
            child: Form(
              key: _formKey,
              child: Column(
                children: [
                  // --- Name ---
                  AppTextField(
                    controller: _nameCtrl,
                    label: "Họ và tên",
                    hintText: "Nhập họ và tên người dùng",
                    validator: (value) {
                      if (value == null || value.isEmpty) {
                        return "Vui lòng nhập họ tên";
                      }
                      return null;
                    },
                  ),
                  const SizedBox(height: 16),

                  // --- Email ---
                  AppTextField(
                    controller: _emailCtrl,
                    label: "Email",
                    hintText: "example@gmail.com",
                    keyboardType: TextInputType.emailAddress,
                    validator: (value) {
                      if (value == null || value.isEmpty) {
                        return "Vui lòng nhập email";
                      }
                      if (!value.contains("@")) {
                        return "Email không hợp lệ";
                      }
                      return null;
                    },
                  ),
                  const SizedBox(height: 16),

                  // --- Password ---
                  if (!isEdit)
                    Column(
                      children: [
                        AppTextField(
                          controller: _passwordCtrl,
                          isPassword: true,
                          label: "Mật khẩu",
                          hintText: "Nhập mật khẩu",
                          validator: (value) {
                            if (value == null || value.isEmpty) {
                              return "Vui lòng nhập mật khẩu";
                            }
                            if (value.length < 6) {
                              return "Mật khẩu tối thiểu 6 ký tự";
                            }
                            return null;
                          },
                        ),
                        const SizedBox(height: 16),
                      ],
                    ),

                  // --- Role Dropdown ---
                  Align(
                    alignment: Alignment.centerLeft,
                    child: Text(
                      "Vai trò",
                      style: context.textStyle14.copyWith(
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                  ),
                  const SizedBox(height: 6),
                  DropdownButtonFormField<String>(
                    initialValue: _selectedRole,
                    decoration: InputDecoration(
                      filled: true,
                      fillColor: Colors.white,
                      contentPadding: const EdgeInsets.symmetric(
                        horizontal: 12,
                        vertical: 12,
                      ),
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(12),
                        borderSide: BorderSide.none,
                      ),
                    ),
                    items: const [
                      DropdownMenuItem(value: "Admin", child: Text("Admin")),
                      DropdownMenuItem(
                        value: "Operator",
                        child: Text("Operator"),
                      ),
                      DropdownMenuItem(
                        value: "Customer",
                        child: Text("Customer"),
                      ),
                    ],
                    onChanged: (val) => setState(() => _selectedRole = val!),
                  ),
                  const SizedBox(height: 16),

                  // --- Status Switch ---
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text("Trạng thái hoạt động", style: context.textStyle14),
                      Switch(
                        value: _isActive,
                        activeThumbColor: colorScheme.primary,
                        onChanged: (val) => setState(() => _isActive = val),
                      ),
                    ],
                  ),
                  const SizedBox(height: 28),

                  // --- Save Button ---
                  AppButton(
                    label: isEdit ? "Cập nhật" : "Tạo mới",
                    type: AppButtonType.primary,
                    onPressed: _onSave,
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
