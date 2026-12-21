import 'package:flutter/material.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/view/home/home_screen.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/view/my_bookings_screen.dart';
import 'package:vexeviet/features/customer-flow/profile/presentation/view/customer_profile_screen.dart';

class CustomerNavigationScreen extends StatefulWidget {
  const CustomerNavigationScreen({super.key});

  @override
  State<CustomerNavigationScreen> createState() =>
      _CustomerNavigationScreenState();
}

class _CustomerNavigationScreenState extends State<CustomerNavigationScreen> {
  int _currentIndex = 0;

  final List<Widget> _tabs = const [
    CustomerHomeScreen(),
    MyBookingsScreen(),
    CustomerProfileScreen(),
  ];

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      body: IndexedStack(
        index: _currentIndex,
        children: _tabs,
      ),
      bottomNavigationBar: NavigationBar(
        height: 70,
        elevation: 8,
        selectedIndex: _currentIndex,
        onDestinationSelected: (index) => setState(() => _currentIndex = index),
        backgroundColor: Colors.white,
        indicatorColor: colorScheme.primary.withValues(alpha: 0.1),
        destinations: [
          NavigationDestination(
            icon: const Icon(Icons.home_outlined),
            selectedIcon: Icon(Icons.home_rounded, color: colorScheme.primary),
            label: 'Trang chủ',
          ),
          NavigationDestination(
            icon: const Icon(Icons.confirmation_number_outlined),
            selectedIcon: Icon(
              Icons.confirmation_number_rounded,
              color: colorScheme.primary,
            ),
            label: 'Vé của tôi',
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
