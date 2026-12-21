import 'package:flutter/material.dart';
import 'package:vexeviet/features/operator-flow/booking/operator_booking_management_screen.dart';
import 'package:vexeviet/features/operator-flow/dashboard-manager/operator_dashboard_screen.dart';
import 'package:vexeviet/features/operator-flow/vehicles/operator_vehicle_management_screen.dart';
import 'package:vexeviet/features/operator-flow/profile/operator_profile_screen.dart';
import 'package:vexeviet/features/operator-flow/trip/operator_trip_management_screen.dart';

class OperatorNavigationScreen extends StatefulWidget {
  const OperatorNavigationScreen({super.key});

  @override
  State<OperatorNavigationScreen> createState() =>
      _OperatorNavigationScreenState();
}

class _OperatorNavigationScreenState extends State<OperatorNavigationScreen> {
  int _currentIndex = 0;

  final List<Widget> _tabs = const [
    OperatorDashboardScreen(),
    OperatorTripManagementScreen(),
    OperatorBookingManagementScreen(),
    OperatorVehicleManagementScreen(),
    OperatorProfileScreen(),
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
            icon: const Icon(Icons.dashboard_outlined),
            selectedIcon: Icon(
              Icons.dashboard_rounded,
              color: colorScheme.primary,
            ),
            label: 'Tổng quan',
          ),
          NavigationDestination(
            icon: const Icon(Icons.directions_bus_outlined),
            selectedIcon: Icon(
              Icons.directions_bus_rounded,
              color: colorScheme.primary,
            ),
            label: 'Chuyến xe',
          ),
          NavigationDestination(
            icon: const Icon(Icons.receipt_long_outlined),
            selectedIcon: Icon(
              Icons.receipt_long_rounded,
              color: colorScheme.primary,
            ),
            label: 'Đơn đặt vé',
          ),
          NavigationDestination(
            icon: const Icon(Icons.directions_bus_outlined),
            selectedIcon: Icon(
              Icons.directions_bus_rounded,
              color: colorScheme.primary,
            ),
            label: 'Xe',
          ),
          NavigationDestination(
            icon: const Icon(Icons.person_outline_rounded),
            selectedIcon: Icon(
              Icons.person_rounded,
              color: colorScheme.primary,
            ),
            label: 'Tài khoản',
          ),
        ],
      ),
    );
  }
}
