import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';

class AdminOperatorFormScreen extends StatefulWidget {
  final Map<String, dynamic>? operatorData; // null = tạo mới, có = chỉnh sửa

  const AdminOperatorFormScreen({super.key, this.operatorData});

  @override
  State<AdminOperatorFormScreen> createState() =>
      _AdminOperatorFormScreenState();
}

class _AdminOperatorFormScreenState extends State<AdminOperatorFormScreen> {
  final _formKey = GlobalKey<FormState>();

  final _nameCtrl = TextEditingController();
  final _emailCtrl = TextEditingController();
  final _phoneCtrl = TextEditingController();
  final _addressCtrl = TextEditingController();
  final _descCtrl = TextEditingController();

  bool _isActive = true;

  @override
  void initState() {
    super.initState();
    if (widget.operatorData != null) {
      final op = widget.operatorData!;
      _nameCtrl.text = op["name"] ?? "";
      _emailCtrl.text = op["email"] ?? "";
      _phoneCtrl.text = op["phone"] ?? "";
      _addressCtrl.text = op["address"] ?? "";
      _descCtrl.text = op["description"] ?? "";
      _isActive = op["status"] == "Active";
    }
  }

  @override
  void dispose() {
    _nameCtrl.dispose();
    _emailCtrl.dispose();
    _phoneCtrl.dispose();
    _addressCtrl.dispose();
    _descCtrl.dispose();
    super.dispose();
  }

  void _onSave() {
    if (!_formKey.currentState!.validate()) return;

    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Xác nhận lưu",
        description: widget.operatorData == null
            ? "Bạn có chắc muốn thêm nhà xe mới không?"
            : "Bạn có chắc muốn cập nhật thông tin nhà xe này không?",
        type: AppDialogType.info,
        confirmText: "Xác nhận",
        cancelText: "Hủy",
        onConfirm: () {
          Navigator.pop(context);
          ScaffoldMessenger.of(context).showSnackBar(
            SnackBar(
              content: Text(
                widget.operatorData == null
                    ? "Thêm nhà xe thành công!"
                    : "Cập nhật nhà xe thành công!",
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
    final isEdit = widget.operatorData != null;
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          isEdit ? "Chỉnh sửa nhà xe" : "Thêm nhà xe mới",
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
                  // --- Operator Name ---
                  AppTextField(
                    controller: _nameCtrl,
                    label: "Tên nhà xe",
                    hintText: "Nhập tên nhà xe",
                    validator: (value) {
                      if (value == null || value.isEmpty) {
                        return "Vui lòng nhập tên nhà xe";
                      }
                      return null;
                    },
                  ),
                  const SizedBox(height: 16),

                  // --- Email ---
                  AppTextField(
                    controller: _emailCtrl,
                    label: "Email",
                    hintText: "contact@vexeviet.vn",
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

                  // --- Phone ---
                  AppTextField(
                    controller: _phoneCtrl,
                    label: "Số điện thoại",
                    hintText: "Nhập số điện thoại liên hệ",
                    keyboardType: TextInputType.phone,
                    validator: (value) {
                      if (value == null || value.isEmpty) {
                        return "Vui lòng nhập số điện thoại";
                      }
                      if (value.length < 9) {
                        return "Số điện thoại không hợp lệ";
                      }
                      return null;
                    },
                  ),
                  const SizedBox(height: 16),

                  // --- Address ---
                  AppTextField(
                    controller: _addressCtrl,
                    label: "Địa chỉ",
                    hintText: "Nhập địa chỉ nhà xe",
                  ),
                  const SizedBox(height: 16),

                  // --- Description ---
                  AppTextField(
                    controller: _descCtrl,
                    label: "Mô tả",
                    hintText: "Nhập mô tả ngắn về nhà xe",
                    maxLines: 3,
                  ),
                  const SizedBox(height: 16),

                  // --- Active Switch ---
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
                    label: isEdit ? "Cập nhật" : "Thêm mới",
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
