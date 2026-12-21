// lib/features/customer-flow/my-bookings/presentation/screen/my_bookings_screen.dart

import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/booking_status.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/my_booking_filter_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/bloc/my_booking_bloc.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/widget/my_booking_filter_bottom_sheet.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/widget/my_booking_tab.dart';

class MyBookingsScreen extends StatefulWidget {
  const MyBookingsScreen({super.key});

  @override
  State<MyBookingsScreen> createState() => _MyBookingsScreenState();
}

class _MyBookingsScreenState extends State<MyBookingsScreen>
    with SingleTickerProviderStateMixin {
  late final TabController _tabController;

  @override
  void initState() {
    super.initState();
    _tabController = TabController(length: 3, vsync: this);
    final initialIndex = context.read<MyBookingBloc>().state.indexTab;
    _tabController.index = initialIndex;
  }

  @override
  void dispose() {
    _tabController.dispose();
    super.dispose();
  }

  void _onTabChanged(int index) {
    context.read<MyBookingBloc>().add(MyBookingChangeTabEvent(index));
  }

  Future<void> _showFilterBottomSheet(MyBookingState state) async {
    final result = await showModalBottomSheet<MyBookingFilterRequest>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) =>
          MyBookingFilterBottomSheet(currentFilter: state.currentFilter),
    );

    if (result != null && mounted) {
      context.read<MyBookingBloc>().add(GetMyBookingsEvent(result));
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return AppScaffold(
      backgroundColor: AppColor.background,
      appBar: AppBar(
        title: Text(
          "Vé của tôi",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
        leading: const SizedBox.shrink(),
        actions: [
          BlocBuilder<MyBookingBloc, MyBookingState>(
            builder: (__, state) {
              final hasActiveFilters = state.currentFilter != MyBookingFilterRequest.empty &&
                  (state.currentFilter.keyword != null ||
                  state.currentFilter.fromProvince != null ||
                  state.currentFilter.toProvince != null ||
                  state.currentFilter.fromDate != null ||
                  state.currentFilter.paymentStatus != null);

              return Stack(
                children: [
                  IconButton(
                    icon: const Icon(Icons.filter_list),
                    onPressed: () => _showFilterBottomSheet(state),
                  ),
                  if (hasActiveFilters)
                    Positioned(
                      right: 8,
                      top: 8,
                      child: Container(
                        width: 8,
                        height: 8,
                        decoration: BoxDecoration(
                          color: colorScheme.error,
                          shape: BoxShape.circle,
                        ),
                      ),
                    ),
                ],
              );
            },
          ),
          const SizedBox(width: 8),
        ],
        bottom: TabBar(
          controller: _tabController,
          onTap: _onTabChanged,
          labelColor: colorScheme.primary,
          unselectedLabelColor: Colors.grey,
          labelStyle: context.textStyle14.copyWith(fontWeight: FontWeight.w600),
          indicatorColor: colorScheme.primary,
          tabs: const [
            Tab(text: "Sắp đi"),
            Tab(text: "Đã đi"),
            Tab(text: "Đã hủy"),
          ],
        ),
      ),
      body: BlocListener<MyBookingBloc, MyBookingState>(
        listenWhen: (p, c) => p.indexTab != c.indexTab,
        listener: (_, state) => _tabController.animateTo(
          state.indexTab,
          duration: const Duration(milliseconds: 300),
          curve: Curves.easeInOut,
        ),
        child: TabBarView(
          controller: _tabController,
          children: [
            MyBookingTab(status: BookingStatus.confirmed),
            MyBookingTab(status: BookingStatus.completed),
            MyBookingTab(status: BookingStatus.cancelled),
          ],
        ),
      ),
    );
  }
}
