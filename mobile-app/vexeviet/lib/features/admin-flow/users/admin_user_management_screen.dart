import 'package:flutter/material.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_badge.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_loader.dart';

class AdminUserManagementScreen extends StatefulWidget {
  const AdminUserManagementScreen({super.key});

  @override
  State<AdminUserManagementScreen> createState() =>
      _AdminUserManagementScreenState();
}

class _AdminUserManagementScreenState extends State<AdminUserManagementScreen> {
  final TextEditingController _searchController = TextEditingController();

  bool _isLoading = false;

  final List<Map<String, dynamic>> _users = [
    {
      "id": 1,
      "name": "Nguyễn Văn A",
      "email": "a@example.com",
      "role": "Customer",
      "status": "Active",
    },
    {
      "id": 2,
      "name": "Trần Thị B",
      "email": "b@operator.com",
      "role": "Operator",
      "status": "Inactive",
    },
    {
      "id": 3,
      "name": "Lê Hoàng C",
      "email": "admin@vexeviet.com",
      "role": "Admin",
      "status": "Active",
    },
    {
      "id": 4,
      "name": "Phạm Minh D",
      "email": "d@operator.com",
      "role": "Operator",
      "status": "Active",
    },
  ];

  List<Map<String, dynamic>> get _filteredUsers {
    final query = _searchController.text.toLowerCase();
    if (query.isEmpty) return _users;
    return _users
        .where(
          (user) =>
              user["name"].toLowerCase().contains(query) ||
              user["email"].toLowerCase().contains(query),
        )
        .toList();
  }

  void _onDeleteUser(int id) {
    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Xóa tài khoản",
        description: "Bạn có chắc muốn xóa người dùng này không?",
        type: AppDialogType.warning,
        confirmText: "Xóa",
        cancelText: "Hủy",
        onConfirm: () {
          setState(() {
            _users.removeWhere((user) => user["id"] == id);
          });
          Navigator.pop(context);
        },
      ),
    );
  }

  void _onAddUser() {
    Navigator.pushNamed(context, AppRouter.adminUserForm);
  }

  void _onEditUser(Map<String, dynamic> user) {
    Navigator.pushNamed(context, AppRouter.adminUserForm, arguments: user);
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          "Quản lý người dùng",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        backgroundColor: colorScheme.surface,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        centerTitle: true,
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _onAddUser,
        icon: const Icon(Icons.add_rounded),
        label: const Text("Thêm người dùng"),
      ),
      body: _isLoading
          ? const Center(child: AppLoader(message: "Đang tải dữ liệu..."))
          : Column(
              children: [
                // --- Search Bar ---
                Padding(
                  padding: const EdgeInsets.all(16),
                  child: TextField(
                    controller: _searchController,
                    onChanged: (_) => setState(() {}),
                    decoration: InputDecoration(
                      hintText: "Tìm người dùng...",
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

                // --- User List ---
                Expanded(
                  child: ListView.builder(
                    padding: const EdgeInsets.symmetric(horizontal: 16),
                    itemCount: _filteredUsers.length,
                    itemBuilder: (__, index) {
                      final user = _filteredUsers[index];
                      return Padding(
                        padding: const EdgeInsets.only(bottom: 12),
                        child: AppCard(
                          padding: const EdgeInsets.all(16),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              // Header row
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  Text(
                                    user["name"],
                                    style: context.textStyle16.copyWith(
                                      fontWeight: FontWeight.w700,
                                    ),
                                  ),
                                  AppBadge(
                                    label: user["status"],
                                    color: user["status"] == "Active"
                                        ? Colors.green
                                        : Colors.orange,
                                  ),
                                ],
                              ),
                              const SizedBox(height: 4),
                              Text(
                                user["email"],
                                style: context.textStyle14.copyWith(
                                  color: Colors.grey[700],
                                ),
                              ),
                              const SizedBox(height: 6),
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  _buildRoleTag(user["role"]),
                                  Row(
                                    children: [
                                      IconButton(
                                        icon: const Icon(
                                          Icons.edit_rounded,
                                          color: Colors.blueAccent,
                                        ),
                                        onPressed: () => _onEditUser(user),
                                      ),
                                      IconButton(
                                        icon: const Icon(
                                          Icons.delete_rounded,
                                          color: Colors.redAccent,
                                        ),
                                        onPressed: () =>
                                            _onDeleteUser(user["id"]),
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

  Widget _buildRoleTag(String role) {
    Color color;
    switch (role) {
      case "Admin":
        color = Colors.purple;
        break;
      case "Operator":
        color = Colors.blue;
        break;
      default:
        color = Colors.grey;
    }

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(
        color: color.withValues(alpha: 0.1),
        borderRadius: BorderRadius.circular(10),
      ),
      child: Text(
        role,
        style: context.textStyle12.copyWith(
          color: color,
          fontWeight: FontWeight.w600,
        ),
      ),
    );
  }
}
