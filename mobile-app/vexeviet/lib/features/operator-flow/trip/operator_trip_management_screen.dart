import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';

import '../../../common/di/injector.dart';
import '../models/operator_trip.dart';
import '../repositories/operator_repository.dart';
import 'bloc/operator_trips_bloc.dart';
import 'bloc/operator_trips_event.dart';
import 'bloc/operator_trips_state.dart';

class OperatorTripManagementScreen extends StatelessWidget {
  const OperatorTripManagementScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return BlocProvider(
      create: (_) => OperatorTripsBloc(getIt<OperatorRepository>())
        ..add(const OperatorTripsFetched()),
      child: const _OperatorTripManagementView(),
    );
  }
}

class _OperatorTripManagementView extends StatefulWidget {
  const _OperatorTripManagementView();

  @override
  State<_OperatorTripManagementView> createState() =>
      _OperatorTripManagementViewState();
}

class _OperatorTripManagementViewState extends State<_OperatorTripManagementView> {
  final _searchController = TextEditingController();
  OperatorRepository get _repo => getIt<OperatorRepository>();
  final _moneyFmt = NumberFormat('#,###');

  // ✅ pin trip vừa sửa/thêm lên đầu
  int? _pinTopTripId;

  // ✅ pin trip vừa xóa xuống cuối (trong trường hợp backend vẫn trả về)
  final Set<int> _pinBottomTripIds = <int>{};

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  int _resolveTripId(OperatorTrip trip) {
    final raw = trip.raw ?? const <String, dynamic>{};
    final id = trip.id ?? raw['id'] ?? raw['tripsId'] ?? 0;
    if (id is int) return id;
    return int.tryParse(id.toString()) ?? 0;
  }

  String _resolveStatus(OperatorTrip trip) {
    final raw = trip.raw ?? const <String, dynamic>{};
    return (raw['status'] ?? trip.status ?? 'SCHEDULED').toString();
  }

  // ✅ ẩn CANCELLED
  bool _isActiveTrip(OperatorTrip trip) {
    final s = _resolveStatus(trip).trim().toUpperCase();
    return s != 'CANCELLED';
  }

  DateTime? _resolveDeparture(OperatorTrip trip) {
    final raw = trip.raw ?? const <String, dynamic>{};
    final v = trip.departureTime ?? raw['departureTime'];
    return _tryParseDate(v)?.toLocal();
  }

  // ✅ sort: pinTop lên đầu, pinBottom xuống cuối, còn lại theo departure desc (mới -> cũ)
  List<OperatorTrip> _applyPinnedSort(List<OperatorTrip> trips) {
    final list = [...trips];
    list.sort((a, b) {
      final aId = _resolveTripId(a);
      final bId = _resolveTripId(b);

      int priority(int id) {
        if (_pinTopTripId != null && id == _pinTopTripId) return 0; // đầu
        if (_pinBottomTripIds.contains(id)) return 2; // cuối
        return 1; // giữa
      }

      final pa = priority(aId);
      final pb = priority(bId);
      if (pa != pb) return pa.compareTo(pb);

      // cùng priority: sort theo departureTime giảm dần
      final da = _resolveDeparture(a);
      final db = _resolveDeparture(b);

      if (da != null && db != null) return db.compareTo(da);
      if (da != null && db == null) return -1;
      if (da == null && db != null) return 1;

      // fallback theo id desc
      return bId.compareTo(aId);
    });
    return list;
  }

  // ✅ filter theo search (tripCode)
  List<OperatorTrip> _filterBySearch(List<OperatorTrip> trips) {
    final query = _searchController.text.toLowerCase().trim();
    if (query.isEmpty) return trips;

    return trips.where((trip) {
      final raw = trip.raw ?? const <String, dynamic>{};
      final code = (trip.tripCode ?? raw['tripCode'] ?? '')
          .toString()
          .toLowerCase();
      return code.contains(query);
    }).toList();
  }

  Future<void> _reloadTrips() async {
    if (!mounted) return;
    context.read<OperatorTripsBloc>().add(const OperatorTripsFetched());
  }

  // ✅ create: cố gắng lấy tripId từ result nếu form trả về (Map/int)
  Future<void> _onCreateTrip() async {
    final result = await Navigator.pushNamed(context, AppRouter.operatorTripForm);

    // Best-effort: form pop về id/raw thì pin được, pop true thì không biết id mới
    final newId = _extractTripIdFromResult(result);
    if (newId != null && newId > 0) {
      _pinTopTripId = newId;
      _pinBottomTripIds.remove(newId);
    }

    if (result == true || result is Map || result is int) {
      await _reloadTrips();
    }
  }

  // ✅ edit: chắc chắn pin top vì raw có id
  Future<void> _onEditTrip(Map<String, dynamic> raw) async {
    final editingId = _extractTripIdFromRaw(raw);
    final result = await Navigator.pushNamed(
      context,
      AppRouter.operatorTripForm,
      arguments: raw,
    );

    if (result == true) {
      if (editingId != null && editingId > 0) {
        _pinTopTripId = editingId;
        _pinBottomTripIds.remove(editingId);
      }
      await _reloadTrips();
    } else if (result is Map || result is int) {
      // nếu form trả về raw/id mới
      final editedId = _extractTripIdFromResult(result) ?? editingId;
      if (editedId != null && editedId > 0) {
        _pinTopTripId = editedId;
        _pinBottomTripIds.remove(editedId);
      }
      await _reloadTrips();
    }
  }

  int? _extractTripIdFromRaw(Map<String, dynamic> raw) {
    final id = raw['id'] ?? raw['tripsId'];
    if (id == null) return null;
    if (id is int) return id;
    return int.tryParse(id.toString());
  }

  int? _extractTripIdFromResult(dynamic result) {
    if (result == null) return null;
    if (result is int) return result;
    if (result is Map) {
      final id = result['id'] ?? result['tripId'] ?? result['tripsId'];
      if (id is int) return id;
      return int.tryParse(id.toString());
    }
    return null;
  }

  void _onDeleteTrip(int id) {
    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Xóa chuyến xe",
        description: "Bạn có chắc muốn xóa chuyến xe này không?",
        type: AppDialogType.warning,
        confirmText: "Xóa",
        cancelText: "Hủy",
        onCancel: () {
          Navigator.pop(context);
        },
        onConfirm: () async {
          Navigator.pop(context);
          try {
            await _repo.deleteTrip(id);

            // ✅ pin xuống cuối (trong trường hợp backend vẫn trả về trip)
            _pinBottomTripIds.add(id);
            if (_pinTopTripId == id) _pinTopTripId = null;

            if (!mounted) return;
            ScaffoldMessenger.of(context).showSnackBar(
              const SnackBar(content: Text('Đã xóa chuyến xe')),
            );

            await _reloadTrips();
          } catch (e) {
            if (!mounted) return;
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(content: Text('Xóa thất bại: $e')),
            );
          }
        },
      ),
    );
  }

  DateTime? _tryParseDate(dynamic v) {
    if (v == null) return null;
    if (v is DateTime) return v;
    try {
      return DateTime.parse(v.toString());
    } catch (_) {
      return null;
    }
  }

  num _resolvePrice(Map<String, dynamic> raw, OperatorTrip trip) {
    final v =
        raw['basePrice'] ?? raw['price'] ?? raw['ticketPrice'] ?? trip.price ?? 0;
    if (v is num) return v;
    return num.tryParse(v.toString()) ?? 0;
  }

  num _resolveSeats(Map<String, dynamic> raw, OperatorTrip trip) {
    final v = raw['totalSeats'] ?? raw['seats'] ?? trip.totalSeats ?? 0;
    if (v is num) return v;
    return num.tryParse(v.toString()) ?? 0;
  }

  String _statusTextByStatus(String status) {
    return status.trim().toUpperCase() != 'CANCELLED'
        ? 'Hoạt động'
        : 'Ngưng hoạt động';
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        surfaceTintColor: Colors.transparent,
        title: Text(
          "Quản lý chuyến xe",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _onCreateTrip,
        icon: const Icon(Icons.add_rounded),
        label: const Text("Tạo chuyến mới"),
      ),
      body: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.all(16),
              child: TextField(
                controller: _searchController,
                onChanged: (_) => setState(() {}),
                decoration: InputDecoration(
                  hintText: "Tìm chuyến xe...",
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
            Expanded(
              child: BlocBuilder<OperatorTripsBloc, OperatorTripsState>(
                builder: (context, state) {
                  if (state.status == OperatorTripsStatus.loading) {
                    return const Center(child: CircularProgressIndicator());
                  }

                  if (state.status == OperatorTripsStatus.failure) {
                    return RefreshIndicator(
                      onRefresh: _reloadTrips,
                      child: ListView(
                        physics: const AlwaysScrollableScrollPhysics(),
                        padding: const EdgeInsets.symmetric(horizontal: 16),
                        children: [
                          const SizedBox(height: 24),
                          Text(
                            "Lỗi tải danh sách chuyến: ${state.error ?? 'unknown'}",
                            style: context.textStyle14.copyWith(color: Colors.redAccent),
                          ),
                          const SizedBox(height: 12),
                          AppButton(
                            label: "Thử lại",
                            onPressed: () => _reloadTrips(),
                          ),
                        ],
                      ),
                    );
                  }

                  // ✅ 1) ẩn CANCELLED
                  final activeTrips = state.trips.where(_isActiveTrip).toList();

                  // ✅ 2) sort theo pinTop/pinBottom
                  final sortedTrips = _applyPinnedSort(activeTrips);

                  // ✅ 3) search trên list đã sort
                  final trips = _filterBySearch(sortedTrips);

                  if (trips.isEmpty) {
                    return RefreshIndicator(
                      onRefresh: _reloadTrips,
                      child: ListView(
                        physics: const AlwaysScrollableScrollPhysics(),
                        padding: const EdgeInsets.symmetric(horizontal: 16),
                        children: const [
                          SizedBox(height: 48),
                          Center(child: Text('Không có chuyến nào')),
                        ],
                      ),
                    );
                  }

                  return RefreshIndicator(
                    onRefresh: _reloadTrips,
                    child: ListView.builder(
                      physics: const AlwaysScrollableScrollPhysics(),
                      padding: const EdgeInsets.symmetric(horizontal: 16),
                      itemCount: trips.length,
                      itemBuilder: (__, index) {
                        final trip = trips[index];
                        final raw = trip.raw ?? const <String, dynamic>{};

                        final tripCode =
                        (trip.tripCode ?? raw['tripCode'] ?? '---').toString();

                        final dep =
                        (trip.departureTime ?? _tryParseDate(raw['departureTime']))
                            ?.toLocal();
                        final departureText = dep == null
                            ? '---'
                            : DateFormat('HH:mm - dd/MM/yyyy').format(dep);

                        final price = _resolvePrice(raw, trip);
                        final seats = _resolveSeats(raw, trip);

                        final apiStatus = _resolveStatus(trip);
                        final statusText = _statusTextByStatus(apiStatus);

                        final badgeBg = Colors.green.withValues(alpha: 0.1);
                        final badgeColor = Colors.green;

                        final tripId = _resolveTripId(trip);

                        return Container(
                          margin: const EdgeInsets.only(bottom: 12),
                          padding: const EdgeInsets.all(16),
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
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Row(
                                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                children: [
                                  Expanded(
                                    child: Text(
                                      tripCode,
                                      style: context.textStyle16.copyWith(
                                        fontWeight: FontWeight.w700,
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
                                      color: badgeBg,
                                      borderRadius: BorderRadius.circular(12),
                                    ),
                                    child: Text(
                                      statusText,
                                      style: context.textStyle12.copyWith(
                                        color: badgeColor,
                                        fontWeight: FontWeight.w600,
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                              const SizedBox(height: 8),
                              Text(
                                'Status: $apiStatus',
                                style: context.textStyle12.copyWith(color: Colors.grey[600]),
                              ),
                              const SizedBox(height: 6),
                              Row(
                                children: [
                                  Expanded(
                                    child: _buildInfoItem(
                                      context,
                                      Icons.schedule_rounded,
                                      departureText,
                                    ),
                                  ),
                                  const SizedBox(width: 12),
                                  Expanded(
                                    child: _buildInfoItem(
                                      context,
                                      Icons.directions_bus_rounded,
                                      apiStatus,
                                    ),
                                  ),
                                ],
                              ),
                              const SizedBox(height: 6),
                              Row(
                                children: [
                                  Expanded(
                                    child: _buildInfoItem(
                                      context,
                                      Icons.event_seat_rounded,
                                      "${seats.toInt()} ghế",
                                    ),
                                  ),
                                  const SizedBox(width: 12),
                                  Expanded(
                                    child: _buildInfoItem(
                                      context,
                                      Icons.attach_money_rounded,
                                      "\$ ${_moneyFmt.format(price)}",
                                    ),
                                  ),
                                ],
                              ),
                              const Divider(height: 20),
                              Row(
                                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                                children: [
                                  Expanded(
                                    child: AppButton(
                                      label: "Chi tiết chuyến",
                                      type: AppButtonType.outline,
                                      onPressed: () => Navigator.pushNamed(
                                        context,
                                        AppRouter.operatorTripDetail,
                                        arguments: {
                                          'tripId': tripId,
                                          'routeTitle': tripCode,
                                        },
                                      ),
                                    ),
                                  ),
                                  const SizedBox(width: 12),
                                  Row(
                                    children: [
                                      IconButton(
                                        icon: const Icon(
                                          Icons.edit_rounded,
                                          color: Colors.blueAccent,
                                        ),
                                        onPressed: () => _onEditTrip(raw),
                                      ),
                                      IconButton(
                                        icon: const Icon(
                                          Icons.delete_rounded,
                                          color: Colors.redAccent,
                                        ),
                                        onPressed: () => _onDeleteTrip(tripId),
                                      ),
                                    ],
                                  ),
                                ],
                              ),
                            ],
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

  Widget _buildInfoItem(BuildContext context, IconData icon, String text) {
    return Row(
      children: [
        Icon(icon, size: 16, color: Colors.grey[700]),
        const SizedBox(width: 6),
        Expanded(
          child: Text(
            text,
            style: context.textStyle14.copyWith(color: Colors.grey[700]),
            overflow: TextOverflow.ellipsis,
            maxLines: 1,
          ),
        ),
      ],
    );
  }
}
