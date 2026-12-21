import 'package:flutter/material.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_badge.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_loader.dart';

class AdminOperatorManagementScreen extends StatefulWidget {
  const AdminOperatorManagementScreen({super.key});

  @override
  State<AdminOperatorManagementScreen> createState() =>
      _AdminOperatorManagementScreenState();
}

class _AdminOperatorManagementScreenState
    extends State<AdminOperatorManagementScreen> {
  final TextEditingController _searchController = TextEditingController();
  final bool _isLoading = false;

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  final List<Map<String, dynamic>> _operators = [
    {
      "id": 1,
      "name": "Nhà xe Phương Trang",
      "email": "contact@phuongtrang.vn",
      "phone": "0909 888 999",
      "trips": 125,
      "status": "Active",
    },
    {
      "id": 2,
      "name": "Xe Thành Bưởi",
      "email": "support@thanhbuoi.com",
      "phone": "0912 345 678",
      "trips": 89,
      "status": "Inactive",
    },
    {
      "id": 3,
      "name": "Hoàng Long Bus",
      "email": "hoanglong@bus.vn",
      "phone": "0901 555 777",
      "trips": 156,
      "status": "Active",
    },
  ];

  List<Map<String, dynamic>> get _filteredOperators {
    final query = _searchController.text.toLowerCase();
    if (query.isEmpty) return _operators;
    return _operators
        .where(
          (op) =>
              op["name"].toLowerCase().contains(query) ||
              op["email"].toLowerCase().contains(query),
        )
        .toList();
  }

  void _onDeleteOperator(int id) {
    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Xóa nhà xe",
        description: "Bạn có chắc muốn xóa nhà xe này không?",
        type: AppDialogType.warning,
        confirmText: "Xóa",
        cancelText: "Hủy",
        onConfirm: () {
          setState(() {
            _operators.removeWhere((e) => e["id"] == id);
          });
          Navigator.pop(context);
        },
      ),
    );
  }

  void _onAddOperator() {
    Navigator.pushNamed(context, AppRouter.adminOperatorForm);
  }

  void _onEditOperator(Map<String, dynamic> operatorData) {
    Navigator.pushNamed(
      context,
      AppRouter.adminOperatorForm,
      arguments: operatorData,
    );
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          "Quản lý nhà xe",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        backgroundColor: colorScheme.surface,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        centerTitle: true,
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _onAddOperator,
        icon: const Icon(Icons.add_rounded),
        label: const Text("Thêm nhà xe"),
      ),
      body: _isLoading
          ? const Center(child: AppLoader(message: "Đang tải dữ liệu..."))
          : Column(
              children: [
                // --- Search Field ---
                Padding(
                  padding: const EdgeInsets.all(16),
                  child: TextField(
                    controller: _searchController,
                    onChanged: (_) => setState(() {}),
                    decoration: InputDecoration(
                      hintText: "Tìm nhà xe...",
                      prefixIcon: const Icon(Icons.search_rounded),
                      filled: true,
                      fillColor: Colors.white,
                      contentPadding: const EdgeInsets.symmetric(
                        horizontal: 12,
                        vertical: 14,
                      ),
                      border: OutlineInputBorder(
                        borderRadius: BorderRadius.circular(14),
                        borderSide: BorderSide.none,
                      ),
                    ),
                  ),
                ),

                // --- List of Operators ---
                Expanded(
                  child: ListView.builder(
                    padding: const EdgeInsets.symmetric(horizontal: 16),
                    itemCount: _filteredOperators.length,
                    itemBuilder: (context, index) {
                      final operator = _filteredOperators[index];
                      return Padding(
                        padding: const EdgeInsets.only(bottom: 12),
                        child: AppCard(
                          padding: const EdgeInsets.all(16),
                          child: Row(
                            children: [
                              // --- Avatar / Logo ---
                              CircleAvatar(
                                radius: 26,
                                backgroundColor: colorScheme.primary.withValues(
                                  alpha: 0.1,
                                ),
                                child: Icon(
                                  Icons.directions_bus_rounded,
                                  color: colorScheme.primary,
                                  size: 26,
                                ),
                              ),
                              const SizedBox(width: 14),

                              // --- Operator Info ---
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Row(
                                      mainAxisAlignment:
                                          MainAxisAlignment.spaceBetween,
                                      children: [
                                        Expanded(
                                          child: Text(
                                            operator["name"],
                                            style: context.textStyle16.copyWith(
                                              fontWeight: FontWeight.w700,
                                            ),
                                            overflow: TextOverflow.ellipsis,
                                          ),
                                        ),
                                        AppBadge(
                                          label: operator["status"],
                                          color: operator["status"] == "Active"
                                              ? Colors.green
                                              : Colors.orange,
                                        ),
                                      ],
                                    ),
                                    const SizedBox(height: 4),
                                    Text(
                                      operator["email"],
                                      style: context.textStyle14.copyWith(
                                        color: Colors.grey[700],
                                      ),
                                    ),
                                    const SizedBox(height: 2),
                                    Text(
                                      "SĐT: ${operator["phone"]}",
                                      style: context.textStyle12.copyWith(
                                        color: Colors.grey[600],
                                      ),
                                    ),
                                    const SizedBox(height: 6),
                                    Text(
                                      "Tổng số chuyến: ${operator["trips"]}",
                                      style: context.textStyle14.copyWith(
                                        color: colorScheme.primary,
                                        fontWeight: FontWeight.w600,
                                      ),
                                    ),
                                  ],
                                ),
                              ),

                              // --- Actions ---
                              const SizedBox(width: 8),
                              Column(
                                children: [
                                  IconButton(
                                    icon: const Icon(
                                      Icons.edit_rounded,
                                      color: Colors.blueAccent,
                                    ),
                                    onPressed: () => _onEditOperator(operator),
                                  ),
                                  IconButton(
                                    icon: const Icon(
                                      Icons.delete_rounded,
                                      color: Colors.redAccent,
                                    ),
                                    onPressed: () =>
                                        _onDeleteOperator(operator["id"]),
                                  ),
                                ],
                              ),
                            ],
                          ),
                        ),
                      );
                    },
                  ),
                ),
              ],
            ),
    );
  }
}
