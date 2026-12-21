import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_dropdown.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';

class AdminRouteFormScreen extends StatefulWidget {
  final Map<String, dynamic>? routeData;

  const AdminRouteFormScreen({super.key, this.routeData});

  @override
  State<AdminRouteFormScreen> createState() => _AdminRouteFormScreenState();
}

class _AdminRouteFormScreenState extends State<AdminRouteFormScreen> {
  final _formKey = GlobalKey<FormState>();

  final _fromCtrl = TextEditingController();
  final _toCtrl = TextEditingController();
  final _distanceCtrl = TextEditingController();
  final _priceCtrl = TextEditingController();

  String? _selectedOperator;
  String? _status = "Active";

  final List<String> _operators = [
    "Phương Trang",
    "Hoàng Long Bus",
    "Thành Bưởi",
    "Mai Linh Express",
  ];

  @override
  void initState() {
    super.initState();
    final data = widget.routeData;

    if (data != null) {
      _fromCtrl.text = data["from"] ?? "";
      _toCtrl.text = data["to"] ?? "";
      _distanceCtrl.text = (data["distance"]?.toString() ?? "");
      _priceCtrl.text = (data["price"]?.toString() ?? "");
      _selectedOperator = data["operator"];
      _status = data["status"];
    }
  }

  void _onSave() {
    if (!_formKey.currentState!.validate()) return;

    final route = {
      "from": _fromCtrl.text.trim(),
      "to": _toCtrl.text.trim(),
      "distance": int.tryParse(_distanceCtrl.text.trim()) ?? 0,
      "price": int.tryParse(_priceCtrl.text.trim()) ?? 0,
      "operator": _selectedOperator,
      "status": _status,
    };

    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Lưu tuyến xe",
        description: "Xác nhận lưu thông tin tuyến xe?",
        type: AppDialogType.success,
        confirmText: "Lưu",
        cancelText: "Hủy",
        onConfirm: () {
          Navigator.pop(context);
          Navigator.pop(context, route);
        },
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final isEdit = widget.routeData != null;
    final title = isEdit ? "Chỉnh sửa tuyến xe" : "Thêm tuyến mới";

    return Scaffold(
      appBar: AppBar(
        title: Text(
          title,
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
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
                  AppTextField(
                    label: "Điểm đi",
                    controller: _fromCtrl,
                    validator: (v) =>
                        v == null || v.isEmpty ? "Không được bỏ trống" : null,
                  ),
                  const SizedBox(height: 16),

                  AppTextField(
                    label: "Điểm đến",
                    controller: _toCtrl,
                    validator: (v) =>
                        v == null || v.isEmpty ? "Không được bỏ trống" : null,
                  ),
                  const SizedBox(height: 16),

                  AppTextField(
                    label: "Khoảng cách (km)",
                    controller: _distanceCtrl,
                    keyboardType: TextInputType.number,
                    validator: (v) {
                      if (v == null || v.isEmpty) return "Không được bỏ trống";
                      if (int.tryParse(v) == null) return "Không hợp lệ";
                      return null;
                    },
                  ),
                  const SizedBox(height: 16),

                  AppTextField(
                    label: "Giá vé gợi ý",
                    controller: _priceCtrl,
                    keyboardType: TextInputType.number,
                    validator: (v) {
                      if (v == null || v.isEmpty) return "Không được bỏ trống";
                      if (int.tryParse(v) == null) return "Không hợp lệ";
                      return null;
                    },
                  ),
                  const SizedBox(height: 16),

                  AppDropdown<String>(
                    label: "Nhà xe phụ trách",
                    value: _selectedOperator,
                    items: _operators,
                    hint: "Chọn nhà xe",
                    onChanged: (val) => setState(() {
                      _selectedOperator = val;
                    }),
                    validator: (v) => v == null ? "Vui lòng chọn nhà xe" : null,
                  ),
                  const SizedBox(height: 16),

                  AppDropdown<String>(
                    label: "Trạng thái",
                    value: _status,
                    items: const ["Active", "Inactive"],
                    onChanged: (val) => setState(() {
                      _status = val;
                    }),
                  ),

                  const SizedBox(height: 32),
                  AppButton(
                    label: isEdit ? "Cập nhật tuyến" : "Tạo tuyến",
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
