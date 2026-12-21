import 'package:flutter/material.dart';
import 'package:vexeviet/common/enums/user_role.dart';
import 'package:vexeviet/features/navigation-flow/admin_navigation_screen.dart';
import 'package:vexeviet/features/navigation-flow/customer_navigation_screen.dart';
import 'package:vexeviet/features/navigation-flow/operator_navigation_screen.dart';

class MainNavigationScreen extends StatelessWidget {
  final UserRole? role;

  const MainNavigationScreen({super.key, this.role});

  @override
  Widget build(BuildContext context) {
    if (role == null) return const CustomerNavigationScreen();

    switch (role) {
      case UserRole.client:
        return const CustomerNavigationScreen();
      case UserRole.operator:
        return const OperatorNavigationScreen();
      case UserRole.admin:
        return const AdminNavigationScreen();
      default:
        return const CustomerNavigationScreen();
    }
  }
}
