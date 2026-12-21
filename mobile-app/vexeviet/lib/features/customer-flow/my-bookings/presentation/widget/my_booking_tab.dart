import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/booking_status.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/my_booking_filter_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/bloc/my_booking_bloc.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/widget/my_booking_card.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/widget/status/my_bookings_loading.dart';

class MyBookingTab extends StatefulWidget {
  final BookingStatus status;

  const MyBookingTab({super.key, required this.status});

  @override
  State<MyBookingTab> createState() => _MyBookingTabState();
}

class _MyBookingTabState extends State<MyBookingTab> {
  @override
  void initState() {
    super.initState();
    context.read<MyBookingBloc>().add(
      GetMyBookingsByStatusEvent(widget.status),
    );
  }

  BookingStatus _getStatusByIndex(int index) {
    switch (index) {
      case 0:
        return BookingStatus.confirmed;
      case 1:
        return BookingStatus.completed;
      case 2:
        return BookingStatus.cancelled;
      default:
        return BookingStatus.confirmed;
    }
  }

  @override
  Widget build(BuildContext context) {
    return BlocBuilder<MyBookingBloc, MyBookingState>(
      builder: (__, state) {
        if (state.status == MyBookingStatus.loading) {
          return const MyBookingsLoading(itemCount: 10);
        }

        if (state.status == MyBookingStatus.failure) {
          return _ErrorView(message: state.errorMessage);
        }

        if (state.bookings.isEmpty) {
          final hasActiveFilters =
              state.currentFilter != MyBookingFilterRequest.empty &&
              (state.currentFilter.keyword != null ||
                  state.currentFilter.fromProvince != null ||
                  state.currentFilter.toProvince != null ||
                  state.currentFilter.fromDate != null ||
                  state.currentFilter.paymentStatus != null);

          return _EmptyView(hasFilters: hasActiveFilters);
        }

        return Column(
          children: [
            if (state.currentFilter != MyBookingFilterRequest.empty)
              _ActiveFilterChips(state: state),

            Expanded(
              child: RefreshIndicator(
                onRefresh: () async {
                  if (state.currentFilter != MyBookingFilterRequest.empty) {
                    context.read<MyBookingBloc>().add(
                      GetMyBookingsEvent(state.currentFilter),
                    );
                  } else {
                    context.read<MyBookingBloc>().add(
                      GetMyBookingsByStatusEvent(
                        _getStatusByIndex(state.indexTab),
                      ),
                    );
                  }
                },
                child: ListView.builder(
                  padding: const EdgeInsets.all(16),
                  itemCount: state.bookings.length,
                  itemBuilder: (_, index) {
                    return MyBookingCard(
                      booking: state.bookings[index],
                      status: widget.status,
                    );
                  },
                ),
              ),
            ),
          ],
        );
      },
    );
  }
}

// Active Filter Chips Widget
class _ActiveFilterChips extends StatelessWidget {
  final MyBookingState state;

  const _ActiveFilterChips({required this.state});

  @override
  Widget build(BuildContext context) {
    final filter = state.currentFilter;
    if (filter == MyBookingFilterRequest.empty) return const SizedBox.shrink();

    final chips = <Widget>[];

    if (filter.keyword != null) {
      chips.add(
        _FilterChip(
          label: 'Tìm: ${filter.keyword}',
          onDeleted: () {
            final newFilter = filter.copyWith(keyword: null);
            context.read<MyBookingBloc>().add(GetMyBookingsEvent(newFilter));
          },
        ),
      );
    }

    if (filter.fromProvince != null) {
      chips.add(
        _FilterChip(
          label: 'Từ: ${filter.fromProvince}',
          onDeleted: () {
            final newFilter = filter.copyWith(fromProvince: null);
            context.read<MyBookingBloc>().add(GetMyBookingsEvent(newFilter));
          },
        ),
      );
    }

    if (filter.toProvince != null) {
      chips.add(
        _FilterChip(
          label: 'Đến: ${filter.toProvince}',
          onDeleted: () {
            final newFilter = filter.copyWith(toProvince: null);
            context.read<MyBookingBloc>().add(GetMyBookingsEvent(newFilter));
          },
        ),
      );
    }

    if (filter.fromDate != null && filter.toDate != null) {
      chips.add(
        _FilterChip(
          label: 'Ngày: ${filter.fromDate} - ${filter.toDate}',
          onDeleted: () {
            final newFilter = filter.copyWith(fromDate: null, toDate: null);
            context.read<MyBookingBloc>().add(GetMyBookingsEvent(newFilter));
          },
        ),
      );
    }

    if (filter.paymentStatus != null) {
      chips.add(
        _FilterChip(
          label: 'TT: ${_getPaymentStatusLabel(filter.paymentStatus!)}',
          onDeleted: () {
            final newFilter = filter.copyWith(paymentStatus: null);
            context.read<MyBookingBloc>().add(GetMyBookingsEvent(newFilter));
          },
        ),
      );
    }

    if (chips.isEmpty) return const SizedBox.shrink();

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
      child: Wrap(
        spacing: 8,
        runSpacing: 8,
        children: [
          ...chips,
          // Clear all button
          ActionChip(
            avatar: const Icon(Icons.clear_all, size: 18, color: AppColor.darkText),
            label: Text(
              'Xóa tất cả',
              style: context.textStyle12.copyWith(fontWeight: FontWeight.w600),
            ),
            backgroundColor: AppColor.background,
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(8),
              side: BorderSide(color: AppColor.primary),
            ),
            onPressed: () {
              context.read<MyBookingBloc>().add(
                GetMyBookingsByStatusEvent(filter.status ?? BookingStatus.confirmed),
              );
            },
          ),
        ],
      ),
    );
  }

  String _getPaymentStatusLabel(String status) {
    switch (status) {
      case 'PAID':
        return 'Đã thanh toán';
      case 'PENDING':
        return 'Chờ thanh toán';
      case 'FAILED':
        return 'Thất bại';
      default:
        return status;
    }
  }
}

class _FilterChip extends StatelessWidget {
  final String label;
  final VoidCallback onDeleted;

  const _FilterChip({required this.label, required this.onDeleted});

  @override
  Widget build(BuildContext context) {
    return Chip(
      label: Text(label),
      deleteIcon: const Icon(Icons.close, size: 18, color: Colors.white),
      onDeleted: onDeleted,
      backgroundColor: AppColor.primary,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(8),
        side: BorderSide(color: AppColor.primary),
      ),
      labelStyle: TextStyle(color: Colors.white, fontSize: 12),
    );
  }
}

class _EmptyView extends StatelessWidget {
  final bool hasFilters;

  const _EmptyView({this.hasFilters = false});

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(
            hasFilters ? Icons.search_off : Icons.confirmation_number_outlined,
            size: 64,
            color: Colors.grey[400],
          ),
          const SizedBox(height: 16),
          Text(
            hasFilters ? "Không tìm thấy vé nào" : "Không có vé nào.",
            style: context.textStyle16.copyWith(color: Colors.grey),
          ),
          if (hasFilters) ...[
            const SizedBox(height: 8),
            Text(
              "Thử thay đổi bộ lọc",
              style: context.textStyle14.copyWith(color: Colors.grey[600]),
            ),
          ],
        ],
      ),
    );
  }
}

class _ErrorView extends StatelessWidget {
  final String message;
  const _ErrorView({required this.message});

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(Icons.error_outline, size: 64, color: Colors.grey[400]),
          const SizedBox(height: 16),
          Text(
            "Có lỗi xảy ra",
            style: context.textStyle16.copyWith(color: Colors.grey),
          ),
          const SizedBox(height: 8),
          Text(
            message,
            style: context.textStyle14.copyWith(color: Colors.grey[600]),
            textAlign: TextAlign.center,
          ),
        ],
      ),
    );
  }
}
