import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';

import '../../../common/di/injector.dart';
import '../repositories/operator_repository.dart';
import 'bloc/operator_bookings_bloc.dart';
import 'operator_booking_detail_screen.dart';

class OperatorBookingManagementScreen extends StatefulWidget {
  const OperatorBookingManagementScreen({super.key});

  @override
  State<OperatorBookingManagementScreen> createState() =>
      _OperatorBookingManagementScreenState();
}

class _OperatorBookingManagementScreenState
    extends State<OperatorBookingManagementScreen> {
  final _searchController = TextEditingController();
  final _scrollController = ScrollController();

  late final OperatorBookingsBloc _bloc;

  String? _status; // null = all
  DateTime? _fromDate;
  DateTime? _toDate;

  final _dateFmt = DateFormat('dd/MM/yyyy');

  @override
  void initState() {
    super.initState();
    _bloc = OperatorBookingsBloc(getIt<OperatorRepository>())
      ..add(const OperatorBookingsFetched(refresh: true));
    _scrollController.addListener(_onScroll);
  }

  @override
  void dispose() {
    _searchController.dispose();
    _scrollController.dispose();
    _bloc.close();
    super.dispose();
  }

  void _onScroll() {
    if (!_scrollController.hasClients) return;
    final maxScroll = _scrollController.position.maxScrollExtent;
    final current = _scrollController.position.pixels;
    if (current >= maxScroll * 0.9) {
      _bloc.add(const OperatorBookingsLoadMore());
    }
  }

  Future<void> _pickFromDate() async {
    final now = DateTime.now();
    final initial = _fromDate ?? now;
    final picked = await showDatePicker(
      context: context,
      initialDate: initial,
      firstDate: DateTime(now.year - 10),
      lastDate: DateTime(now.year + 10),
      helpText: 'Chọn TỪ ngày',
    );
    if (picked == null) return;

    setState(() {
      _fromDate = DateTime(picked.year, picked.month, picked.day);
      // nếu from > to thì auto kéo to = from cho khỏi lỗi
      if (_toDate != null && _fromDate!.isAfter(_toDate!)) {
        _toDate = _fromDate;
      }
    });

    _applyFilter();
  }

  Future<void> _pickToDate() async {
    final now = DateTime.now();
    final initial = _toDate ?? (_fromDate ?? now);
    final picked = await showDatePicker(
      context: context,
      initialDate: initial,
      firstDate: DateTime(now.year - 10),
      lastDate: DateTime(now.year + 10),
      helpText: 'Chọn ĐẾN ngày',
    );
    if (picked == null) return;

    setState(() {
      _toDate = DateTime(picked.year, picked.month, picked.day);
      // nếu to < from thì auto kéo from = to cho khỏi lỗi
      if (_fromDate != null && _toDate!.isBefore(_fromDate!)) {
        _fromDate = _toDate;
      }
    });

    _applyFilter();
  }

  void _clearDates() {
    if (_fromDate == null && _toDate == null) return;
    setState(() {
      _fromDate = null;
      _toDate = null;
    });
    _applyFilter();
  }

  void _applyFilter() {
    // ✅ để search BKG dễ: trim + uppercase
    final keyword = _searchController.text.trim().toUpperCase();

    debugPrint(
      'APPLY FILTER => status=$_status keyword=$keyword from=$_fromDate to=$_toDate',
    );

    _bloc.add(
      OperatorBookingsFilterChanged(
        status: _status,
        searchKeyword: keyword.isEmpty ? null : keyword,
        fromDate: _fromDate,
        toDate: _toDate,
      ),
    );
  }

  String _dateText(DateTime? d, String placeholder) {
    if (d == null) return placeholder;
    return _dateFmt.format(d);
  }

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;
    final moneyFmt = NumberFormat('#,###');

    return BlocProvider.value(
      value: _bloc,
      child: Scaffold(
        backgroundColor: cs.surface,
        appBar: AppBar(
          title: const Text('Quản lý booking'),
          centerTitle: true,
          backgroundColor: cs.surface,
          elevation: 0,
        ),
        body: Column(
          children: [
            // Search
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
              child: TextField(
                controller: _searchController,
                onChanged: (_) => _applyFilter(),
                onSubmitted: (_) => _applyFilter(),
                decoration: InputDecoration(
                  hintText: 'Tìm theo tên tuyến đường',
                  prefixIcon: const Icon(Icons.search_rounded),
                  suffixIcon: IconButton(
                    icon: const Icon(Icons.tune_rounded),
                    onPressed: _applyFilter,
                  ),
                  filled: true,
                  fillColor: Colors.white,
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(14),
                    borderSide: BorderSide.none,
                  ),
                ),
              ),

            ),

            // Status + Date pickers + Refresh
            Padding(
              padding: const EdgeInsets.fromLTRB(16, 0, 16, 8),
              child: Column(
                children: [
                  Row(
                    children: [
                      Expanded(
                        child: DropdownButtonFormField<String?>(
                          value: _status,
                          items: const [
                            DropdownMenuItem<String?>(
                              value: null,
                              child: Text('Tất cả trạng thái'),
                            ),
                            DropdownMenuItem<String?>(
                              value: 'PENDING',
                              child: Text('PENDING'),
                            ),
                            DropdownMenuItem<String?>(
                              value: 'CONFIRMED',
                              child: Text('CONFIRMED'),
                            ),
                            DropdownMenuItem<String?>(
                              value: 'COMPLETED',
                              child: Text('COMPLETED'),
                            ),
                            DropdownMenuItem<String?>(
                              value: 'CANCELLED',
                              child: Text('CANCELLED'),
                            ),
                          ],
                          onChanged: (v) {
                            setState(() => _status = v);
                            _applyFilter();
                          },
                          decoration: InputDecoration(
                            filled: true,
                            fillColor: Colors.white,
                            border: OutlineInputBorder(
                              borderRadius: BorderRadius.circular(14),
                              borderSide: BorderSide.none,
                            ),
                          ),
                        ),
                      ),
                      const SizedBox(width: 10),
                      IconButton(
                        tooltip: 'Refresh',
                        onPressed: () => _bloc.add(
                          const OperatorBookingsFetched(refresh: true),
                        ),
                        icon: const Icon(Icons.refresh_rounded),
                      ),
                    ],
                  ),
                  const SizedBox(height: 10),

                  Row(
                    children: [
                      Expanded(
                        child: InkWell(
                          borderRadius: BorderRadius.circular(14),
                          onTap: _pickFromDate,
                          child: Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 12,
                              vertical: 12,
                            ),
                            decoration: BoxDecoration(
                              color: Colors.white,
                              borderRadius: BorderRadius.circular(14),
                            ),
                            child: Row(
                              children: [
                                const Icon(Icons.event_rounded, size: 18),
                                const SizedBox(width: 8),
                                Expanded(
                                  child: Text(
                                    _dateText(_fromDate, 'Từ ngày'),
                                    overflow: TextOverflow.ellipsis,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: InkWell(
                          borderRadius: BorderRadius.circular(14),
                          onTap: _pickToDate,
                          child: Container(
                            padding: const EdgeInsets.symmetric(
                              horizontal: 12,
                              vertical: 12,
                            ),
                            decoration: BoxDecoration(
                              color: Colors.white,
                              borderRadius: BorderRadius.circular(14),
                            ),
                            child: Row(
                              children: [
                                const Icon(Icons.event_available_rounded,
                                    size: 18),
                                const SizedBox(width: 8),
                                Expanded(
                                  child: Text(
                                    _dateText(_toDate, 'Đến ngày'),
                                    overflow: TextOverflow.ellipsis,
                                  ),
                                ),
                              ],
                            ),
                          ),
                        ),
                      ),
                      const SizedBox(width: 10),
                      IconButton(
                        tooltip: 'Xóa ngày',
                        onPressed: _clearDates,
                        icon: const Icon(Icons.close_rounded),
                      ),
                    ],
                  ),
                ],
              ),
            ),

            Expanded(
              child: BlocBuilder<OperatorBookingsBloc, OperatorBookingsState>(
                bloc: _bloc,
                builder: (context, state) {
                  if (state.status == OperatorBookingsStatus.loading &&
                      state.bookings.isEmpty) {
                    return const Center(child: CircularProgressIndicator());
                  }
                  if (state.status == OperatorBookingsStatus.failure) {
                    return Center(
                      child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Text(
                          'Lỗi: ${state.error ?? 'unknown'}',
                          style: const TextStyle(color: Colors.redAccent),
                          textAlign: TextAlign.center,
                        ),
                      ),
                    );
                  }

                  if (state.bookings.isEmpty) {
                    return const Center(child: Text('Không có booking'));
                  }

                  return RefreshIndicator(
                    onRefresh: () async {
                      _bloc.add(const OperatorBookingsFetched(refresh: true));
                    },
                    child: ListView.builder(
                      controller: _scrollController,
                      physics: const AlwaysScrollableScrollPhysics(),
                      padding: const EdgeInsets.symmetric(
                        horizontal: 16,
                        vertical: 8,
                      ),
                      itemCount: state.bookings.length + 1,
                      itemBuilder: (_, index) {
                        if (index == state.bookings.length) {
                          if (state.hasReachedMax) {
                            return const SizedBox(height: 24);
                          }
                          return const Padding(
                            padding: EdgeInsets.all(12),
                            child: Center(child: CircularProgressIndicator()),
                          );
                        }

                        final b = state.bookings[index];
                        final code = b.bookingCode ?? '---';
                        final status = (b.status ?? '').toUpperCase();
                        final route = b.routeName ?? '---';
                        final pax = b.passengerName ?? '---';
                        final phone = b.passengerPhone ?? '---';
                        final seat = b.seatNumbers ?? '---';
                        final price = b.totalPrice ?? 0;

                        final color = _statusColor(status);

                        return Container(
                          margin: const EdgeInsets.only(bottom: 12),
                          padding: const EdgeInsets.all(14),
                          decoration: BoxDecoration(
                            color: Colors.white,
                            borderRadius: BorderRadius.circular(16),
                            boxShadow: [
                              BoxShadow(
                                color: Colors.black.withValues(alpha: 0.05),
                                blurRadius: 8,
                                offset: const Offset(0, 3),
                              ),
                            ],
                          ),
                          child: InkWell(
                            onTap: () {
                              final id = b.id ?? 0;
                              Navigator.push(
                                context,
                                MaterialPageRoute(
                                  builder: (_) =>
                                      OperatorBookingDetailScreen(bookingId: id),
                                ),
                              );
                            },
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Row(
                                  mainAxisAlignment:
                                  MainAxisAlignment.spaceBetween,
                                  children: [
                                    Expanded(
                                      child: Text(
                                        code,
                                        style: const TextStyle(
                                          fontSize: 16,
                                          fontWeight: FontWeight.w800,
                                        ),
                                        overflow: TextOverflow.ellipsis,
                                      ),
                                    ),
                                    Container(
                                      padding: const EdgeInsets.symmetric(
                                        horizontal: 10,
                                        vertical: 4,
                                      ),
                                      decoration: BoxDecoration(
                                        color: color.withValues(alpha: 0.12),
                                        borderRadius: BorderRadius.circular(12),
                                      ),
                                      child: Text(
                                        status.isEmpty ? '---' : status,
                                        style: TextStyle(
                                          color: color,
                                          fontWeight: FontWeight.w700,
                                        ),
                                      ),
                                    ),
                                  ],
                                ),
                                const SizedBox(height: 8),
                                Text(
                                  route,
                                  style: const TextStyle(
                                    fontWeight: FontWeight.w700,
                                  ),
                                ),
                                const SizedBox(height: 4),
                                Text('Hành khách: $pax • $phone'),
                                const SizedBox(height: 4),
                                Text('Ghế: $seat'),
                                const SizedBox(height: 4),
                                Text('Tổng: \$ ${moneyFmt.format(price)}'),
                              ],
                            ),
                          ),
                        );
                      },
                    ),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}

Color _statusColor(String status) {
  final s = status.toUpperCase();
  switch (s) {
    case 'CONFIRMED':
      return Colors.green;
    case 'PENDING':
      return Colors.orange;
    case 'COMPLETED':
      return Colors.blue;
    case 'CANCELLED':
      return Colors.redAccent;
    default:
      return Colors.grey;
  }
}
