import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/features/admin-flow/dashboard/admin_dashboard_screen.dart';
import 'package:vexeviet/features/admin-flow/operators/admin_operator_management_screen.dart';
import 'package:vexeviet/features/admin-flow/users/admin_user_management_screen.dart';

class AdminNavigationScreen extends StatefulWidget {
  const AdminNavigationScreen({super.key});

  @override
  State<AdminNavigationScreen> createState() => _AdminNavigationScreenState();
}

class _AdminNavigationScreenState extends State<AdminNavigationScreen> {
  int _currentIndex = 0;

  final List<Widget> _tabs = const [
    AdminDashboardScreen(),
    AdminUserManagementScreen(),
    AdminOperatorManagementScreen(),
    AdminReportsScreen(),
    AdminProfileScreen(),
  ];

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      body: _tabs[_currentIndex],
      bottomNavigationBar: NavigationBar(
        height: 70,
        elevation: 8,
        selectedIndex: _currentIndex,
        onDestinationSelected: (index) => setState(() => _currentIndex = index),
        backgroundColor: Colors.white,
        indicatorColor: colorScheme.primary.withValues(alpha: 0.1),
        destinations: [
          NavigationDestination(
            icon: const Icon(Icons.dashboard_customize_outlined),
            selectedIcon: Icon(
              Icons.dashboard_customize_rounded,
              color: colorScheme.primary,
            ),
            label: 'Tổng quan',
          ),
          NavigationDestination(
            icon: const Icon(Icons.group_outlined),
            selectedIcon: Icon(Icons.group_rounded, color: colorScheme.primary),
            label: 'Người dùng',
          ),
          NavigationDestination(
            icon: const Icon(Icons.directions_bus_outlined),
            selectedIcon: Icon(
              Icons.directions_bus_rounded,
              color: colorScheme.primary,
            ),
            label: 'Nhà xe',
          ),
          NavigationDestination(
            icon: const Icon(Icons.bar_chart_outlined),
            selectedIcon: Icon(
              Icons.bar_chart_rounded,
              color: colorScheme.primary,
            ),
            label: 'Báo cáo',
          ),
          NavigationDestination(
            icon: const Icon(Icons.settings_outlined),
            selectedIcon: Icon(
              Icons.settings_rounded,
              color: colorScheme.primary,
            ),
            label: 'Cài đặt',
          ),
        ],
      ),
    );
  }
}

// Dummy screens (sẽ chi tiết hóa sau)

class AdminReportsScreen extends StatelessWidget {
  const AdminReportsScreen({super.key});

  @override
  Widget build(BuildContext context) =>
      Center(child: Text("Admin Reports", style: context.textStyle18));
}

class AdminProfileScreen extends StatelessWidget {
  const AdminProfileScreen({super.key});

  @override
  Widget build(BuildContext context) =>
      Center(child: Text("Admin Profile", style: context.textStyle18));
}
