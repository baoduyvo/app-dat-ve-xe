import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_badge.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_loader.dart';

class AdminRouteManagementScreen extends StatefulWidget {
  const AdminRouteManagementScreen({super.key});

  @override
  State<AdminRouteManagementScreen> createState() =>
      _AdminRouteManagementScreenState();
}

class _AdminRouteManagementScreenState
    extends State<AdminRouteManagementScreen> {
  final TextEditingController _searchController = TextEditingController();
  bool _isLoading = false;

  final List<Map<String, dynamic>> _routes = [
    {
      "id": 1,
      "from": "TP. Hồ Chí Minh",
      "to": "Đà Lạt",
      "distance": 310,
      "price": 280000,
      "operator": "Phương Trang",
      "status": "Active",
    },
    {
      "id": 2,
      "from": "Hà Nội",
      "to": "Nha Trang",
      "distance": 1290,
      "price": 720000,
      "operator": "Hoàng Long Bus",
      "status": "Active",
    },
    {
      "id": 3,
      "from": "Đà Nẵng",
      "to": "Huế",
      "distance": 92,
      "price": 150000,
      "operator": "Thành Bưởi",
      "status": "Inactive",
    },
  ];

  List<Map<String, dynamic>> get _filteredRoutes {
    final query = _searchController.text.toLowerCase();
    if (query.isEmpty) return _routes;
    return _routes
        .where(
          (r) =>
              r["from"].toLowerCase().contains(query) ||
              r["to"].toLowerCase().contains(query) ||
              r["operator"].toLowerCase().contains(query),
        )
        .toList();
  }

  void _onDeleteRoute(int id) {
    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Xóa tuyến xe",
        description: "Bạn có chắc muốn xóa tuyến xe này không?",
        type: AppDialogType.warning,
        confirmText: "Xóa",
        cancelText: "Hủy",
        onConfirm: () {
          setState(() {
            _routes.removeWhere((r) => r["id"] == id);
          });
          Navigator.pop(context);
        },
      ),
    );
  }

  void _onAddRoute() {
    Navigator.pushNamed(context, AppRouter.adminRouteForm);
  }

  void _onEditRoute(Map<String, dynamic> route) {
    Navigator.pushNamed(context, AppRouter.adminRouteForm, arguments: route);
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final currency = NumberFormat('#,###');

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          "Quản lý tuyến xe",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        backgroundColor: colorScheme.surface,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        centerTitle: true,
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _onAddRoute,
        icon: const Icon(Icons.add_rounded),
        label: const Text("Thêm tuyến mới"),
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
                      hintText: "Tìm tuyến xe...",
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

                // --- Route List ---
                Expanded(
                  child: ListView.builder(
                    padding: const EdgeInsets.symmetric(horizontal: 16),
                    itemCount: _filteredRoutes.length,
                    itemBuilder: (context, index) {
                      final route = _filteredRoutes[index];
                      return Padding(
                        padding: const EdgeInsets.only(bottom: 12),
                        child: AppCard(
                          padding: const EdgeInsets.all(16),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              // Header
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  Text(
                                    "${route["from"]} → ${route["to"]}",
                                    style: context.textStyle16.copyWith(
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                  AppBadge(
                                    label: route["status"],
                                    color: route["status"] == "Active"
                                        ? Colors.green
                                        : Colors.orange,
                                  ),
                                ],
                              ),
                              const SizedBox(height: 8),

                              // Info
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  _buildInfoItem(
                                    context,
                                    Icons.business_rounded,
                                    route["operator"],
                                  ),
                                  _buildInfoItem(
                                    context,
                                    Icons.route_rounded,
                                    "${route["distance"]} km",
                                  ),
                                ],
                              ),
                              const SizedBox(height: 6),
                              Text(
                                "Giá vé trung bình: ${currency.format(route["price"])}đ",
                                style: context.textStyle14.copyWith(
                                  color: colorScheme.primary,
                                  fontWeight: FontWeight.w600,
                                ),
                              ),

                              const Divider(height: 20),

                              // Actions
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  AppButton(
                                    label: "Chi tiết",
                                    type: AppButtonType.outline,
                                    onPressed: () {
                                      // TODO: navigate to AdminRouteDetailScreen
                                    },
                                  ),
                                  Row(
                                    children: [
                                      IconButton(
                                        icon: const Icon(
                                          Icons.edit_rounded,
                                          color: Colors.blueAccent,
                                        ),
                                        onPressed: () => _onEditRoute(route),
                                      ),
                                      IconButton(
                                        icon: const Icon(
                                          Icons.delete_rounded,
                                          color: Colors.redAccent,
                                        ),
                                        onPressed: () =>
                                            _onDeleteRoute(route["id"]),
                                      ),
                                    ],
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

  Widget _buildInfoItem(BuildContext context, IconData icon, String text) {
    return Row(
      children: [
        Icon(icon, size: 16, color: Colors.grey[700]),
        const SizedBox(width: 6),
        Text(
          text,
          style: context.textStyle14.copyWith(color: Colors.grey[700]),
        ),
      ],
    );
  }
}
