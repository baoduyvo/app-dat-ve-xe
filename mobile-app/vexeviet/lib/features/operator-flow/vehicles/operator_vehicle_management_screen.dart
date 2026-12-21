import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';

import '../../../common/di/injector.dart';
import '../models/operator_vehicle.dart';
import '../repositories/operator_repository.dart';
import 'bloc/operator_vehicles_bloc.dart';
import 'bloc/operator_vehicles_event.dart';
import 'bloc/operator_vehicles_state.dart';

class OperatorVehicleManagementScreen extends StatelessWidget {
  const OperatorVehicleManagementScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return BlocProvider(
      create: (_) => OperatorVehiclesBloc(getIt<OperatorRepository>())
        ..add(const OperatorVehiclesFetched()),
      child: const _OperatorVehicleManagementView(),
    );
  }
}

class _OperatorVehicleManagementView extends StatefulWidget {
  const _OperatorVehicleManagementView();

  @override
  State<_OperatorVehicleManagementView> createState() =>
      _OperatorVehicleManagementViewState();
}

class _OperatorVehicleManagementViewState
    extends State<_OperatorVehicleManagementView> {
  final _searchController = TextEditingController();

  // ✅ pin xe vừa thêm/sửa lên đầu
  int? _pinTopVehicleId;

  // ✅ pin xe vừa xóa xuống cuối
  final Set<int> _pinBottomVehicleIds = <int>{};

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  int _resolveVehicleId(OperatorVehicle v) {
    final raw = v.raw ?? const <String, dynamic>{};
    final id = v.id ?? raw['id'] ?? 0;
    if (id is int) return id;
    return int.tryParse(id.toString()) ?? 0;
  }

  bool _resolveActive(OperatorVehicle v) {
    final raw = v.raw ?? const <String, dynamic>{};
    return (raw['active'] ?? true) == true;
  }

  List<OperatorVehicle> _filtered(List<OperatorVehicle> vehicles) {
    final q = _searchController.text.toLowerCase().trim();
    if (q.isEmpty) return vehicles;

    return vehicles.where((v) {
      final raw = v.raw ?? const <String, dynamic>{};

      final plate =
      (v.plateNumber ?? raw['plateNumber'] ?? '').toString().toLowerCase();
      final type =
      (v.vehicleType ?? raw['vehicleType'] ?? '').toString().toLowerCase();

      final brand = (raw['brand'] ?? '').toString().toLowerCase();
      final model = (raw['model'] ?? '').toString().toLowerCase();

      final id = (v.id ?? raw['id'] ?? '').toString().toLowerCase();

      return plate.contains(q) ||
          type.contains(q) ||
          brand.contains(q) ||
          model.contains(q) ||
          id.contains(q);
    }).toList();
  }

  // ✅ sort: pinTop lên đầu, pinBottom xuống cuối, còn lại: active=true trước active=false
  List<OperatorVehicle> _applyPinnedSort(List<OperatorVehicle> vehicles) {
    final list = [...vehicles];
    list.sort((a, b) {
      final aId = _resolveVehicleId(a);
      final bId = _resolveVehicleId(b);

      int priority(int id) {
        if (_pinTopVehicleId != null && id == _pinTopVehicleId) return 0; // đầu
        if (_pinBottomVehicleIds.contains(id)) return 3; // cuối
        return 1; // bình thường
      }

      final pa = priority(aId);
      final pb = priority(bId);
      if (pa != pb) return pa.compareTo(pb);

      // cùng priority: active=true lên trước
      final aActive = _resolveActive(a);
      final bActive = _resolveActive(b);
      if (aActive != bActive) return aActive ? -1 : 1;

      // fallback: id desc (mới -> cũ)
      return bId.compareTo(aId);
    });
    return list;
  }

  String _activeText(bool active) => active ? 'Hoạt động' : 'Ngưng hoạt động';

  void _onDeleteVehicle(int id) {
    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Xóa xe",
        description: "Bạn có chắc muốn xóa xe này không?",
        type: AppDialogType.warning,
        confirmText: "Xóa",
        cancelText: "Hủy",
        onCancel: () {
          Navigator.pop(context);
        },
        onConfirm: () {
          Navigator.pop(context);

          _pinBottomVehicleIds.add(id);
          if (_pinTopVehicleId == id) _pinTopVehicleId = null;

          context.read<OperatorVehiclesBloc>().add(OperatorVehicleDeleted(id));
        },
      ),
    );
  }

  Future<void> _refresh() async {
    if (!mounted) return;
    context.read<OperatorVehiclesBloc>().add(const OperatorVehiclesFetched());
  }

  // Best-effort: lấy id từ result (int hoặc Map)
  int? _extractVehicleIdFromResult(dynamic result) {
    if (result == null) return null;
    if (result is int) return result;
    if (result is Map) {
      final id = result['id'] ?? result['vehicleId'];
      if (id is int) return id;
      return int.tryParse(id.toString());
    }
    return null;
  }

  Future<void> _onAddVehicle() async {
    final result =
    await Navigator.pushNamed(context, AppRouter.operatorVehicleForm);

    final newId = _extractVehicleIdFromResult(result);
    if (newId != null && newId > 0) {
      _pinTopVehicleId = newId;
      _pinBottomVehicleIds.remove(newId);
    }

    if ((result == true || result is int || result is Map) && mounted) {
      await _refresh();
    }
  }

  void _showVehicleDetailSheet(BuildContext context, OperatorVehicle v) {
    final raw = v.raw ?? const <String, dynamic>{};

    String s(dynamic x, [String fallback = '---']) =>
        (x == null || x.toString().trim().isEmpty) ? fallback : x.toString();

    final plate = s(v.plateNumber ?? raw['plateNumber']);
    final type = s(v.vehicleType ?? raw['vehicleType']);
    final brand = s(raw['brand']);
    final model = s(raw['model']);
    final year = s(raw['manufactureYear']);
    final seats = s(v.totalSeats ?? raw['totalSeats']);
    final floors = s(raw['floorCount']);

    final amenities = raw['amenities'];
    bool? wifi;
    bool? ac;
    if (amenities is Map) {
      final w = amenities['wifi'];
      final a = amenities['ac'];
      if (w is bool) wifi = w;
      if (a is bool) ac = a;
    }

    final active = (raw['active'] ?? true) == true;

    showModalBottomSheet(
      context: context,
      showDragHandle: true,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(18)),
      ),
      builder: (_) {
        return Padding(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 20),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                "Chi tiết xe",
                style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
              ),
              const SizedBox(height: 12),
              _kv("Biển số", plate),
              _kv("Loại xe", type),
              _kv("Hãng", brand),
              _kv("Model", model),
              _kv("Năm SX", year),
              _kv("Tổng ghế", seats),
              _kv("Số tầng", floors),
              _kv("Wifi", wifi == null ? '---' : (wifi! ? 'Có' : 'Không')),
              _kv("AC", ac == null ? '---' : (ac! ? 'Có' : 'Không')),
              const SizedBox(height: 10),
              Align(
                alignment: Alignment.centerLeft,
                child: Container(
                  padding:
                  const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                  decoration: BoxDecoration(
                    color: (active ? Colors.green : Colors.orange)
                        .withValues(alpha: 0.12),
                    borderRadius: BorderRadius.circular(12),
                  ),
                  child: Text(
                    _activeText(active),
                    style: context.textStyle12.copyWith(
                      fontWeight: FontWeight.w700,
                      color: active ? Colors.green : Colors.orange,
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 8),
            ],
          ),
        );
      },
    );
  }

  Widget _kv(String k, String v) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(width: 100, child: Text(k, style: context.textStyle14)),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              v,
              style: context.textStyle14.copyWith(color: Colors.grey[800]),
            ),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          "Quản lý xe",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: _onAddVehicle,
        icon: const Icon(Icons.add_rounded),
        label: const Text("Thêm xe mới"),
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
                  hintText: "Tìm xe (biển số, loại xe, hãng, model...)",
                  prefixIcon: const Icon(Icons.search_rounded),
                  filled: true,
                  fillColor: Colors.white,
                  contentPadding:
                  const EdgeInsets.symmetric(horizontal: 12, vertical: 14),
                  border: OutlineInputBorder(
                    borderRadius: BorderRadius.circular(14),
                    borderSide: BorderSide.none,
                  ),
                ),
              ),
            ),
            Expanded(
              child: BlocBuilder<OperatorVehiclesBloc, OperatorVehiclesState>(
                builder: (context, state) {
                  if (state.status == OperatorVehiclesStatus.loading) {
                    return const Center(child: CircularProgressIndicator());
                  }

                  if (state.status == OperatorVehiclesStatus.failure) {
                    return RefreshIndicator(
                      onRefresh: _refresh,
                      child: ListView(
                        physics: const AlwaysScrollableScrollPhysics(),
                        padding: const EdgeInsets.all(16),
                        children: [
                          const SizedBox(height: 24),
                          Text(
                            "Lỗi tải danh sách xe: ${state.error ?? 'unknown'}",
                            style: context.textStyle14
                                .copyWith(color: Colors.redAccent),
                          ),
                          const SizedBox(height: 12),
                          ElevatedButton(
                            onPressed: _refresh,
                            child: const Text("Thử lại"),
                          ),
                        ],
                      ),
                    );
                  }

                  // ✅ lọc theo search
                  final filtered = _filtered(state.vehicles);

                  // ✅ sort theo pinTop/pinBottom + active
                  final vehicles = _applyPinnedSort(filtered);

                  if (vehicles.isEmpty) {
                    return RefreshIndicator(
                      onRefresh: _refresh,
                      child: ListView(
                        physics: const AlwaysScrollableScrollPhysics(),
                        padding: const EdgeInsets.all(16),
                        children: const [
                          SizedBox(height: 48),
                          Center(child: Text('Không có xe phù hợp')),
                        ],
                      ),
                    );
                  }

                  return RefreshIndicator(
                    onRefresh: _refresh,
                    child: ListView.builder(
                      physics: const AlwaysScrollableScrollPhysics(),
                      padding: const EdgeInsets.all(16),
                      itemCount: vehicles.length,
                      itemBuilder: (__, index) {
                        final vehicle = vehicles[index];
                        final raw = vehicle.raw ?? const <String, dynamic>{};

                        final plate =
                        (vehicle.plateNumber ?? raw['plateNumber'] ?? '---')
                            .toString();
                        final type = (vehicle.vehicleType ??
                            raw['vehicleType'] ??
                            '---')
                            .toString();
                        final seats = (vehicle.totalSeats ??
                            (raw['totalSeats'] as num?)?.toInt() ??
                            0)
                            .toString();

                        final active = (raw['active'] ?? true) == true;
                        final statusText = _activeText(active);
                        final badgeBg = (active ? Colors.green : Colors.orange)
                            .withValues(alpha: 0.12);
                        final badgeColor =
                        active ? Colors.green : Colors.orange;

                        final id = _resolveVehicleId(vehicle);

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
                                children: [
                                  Expanded(
                                    child: Text(
                                      plate,
                                      style: context.textStyle16.copyWith(
                                          fontWeight: FontWeight.w700),
                                    ),
                                  ),
                                  Container(
                                    padding: const EdgeInsets.symmetric(
                                        horizontal: 10, vertical: 4),
                                    decoration: BoxDecoration(
                                      color: badgeBg,
                                      borderRadius: BorderRadius.circular(12),
                                    ),
                                    child: Text(
                                      statusText,
                                      style: context.textStyle12.copyWith(
                                        color: badgeColor,
                                        fontWeight: FontWeight.w700,
                                      ),
                                    ),
                                  ),
                                ],
                              ),
                              const SizedBox(height: 6),
                              Text(
                                type,
                                style: context.textStyle14
                                    .copyWith(color: Colors.grey[700]),
                              ),
                              const SizedBox(height: 6),
                              Text(
                                "$seats ghế",
                                style: context.textStyle14
                                    .copyWith(color: Colors.grey[700]),
                              ),
                              const SizedBox(height: 12),
                              Row(
                                children: [
                                  // ✅ ĐÃ ẨN nút "Xem ghế"
                                  // ✅ Chỉ còn Chi tiết + Edit + Delete

                                  OutlinedButton.icon(
                                    onPressed: () =>
                                        _showVehicleDetailSheet(context, vehicle),
                                    icon: const Icon(Icons.info_outline_rounded),
                                    label: const Text("Chi tiết"),
                                    style: OutlinedButton.styleFrom(
                                      shape: RoundedRectangleBorder(
                                        borderRadius: BorderRadius.circular(12),
                                      ),
                                    ),
                                  ),
                                  const SizedBox(width: 10),

                                  IconButton(
                                    icon: const Icon(Icons.edit_rounded,
                                        color: Colors.blueAccent),
                                    onPressed: () async {
                                      // edit => pin top theo id
                                      _pinTopVehicleId = id;
                                      _pinBottomVehicleIds.remove(id);

                                      final result = await Navigator.pushNamed(
                                        context,
                                        AppRouter.operatorVehicleForm,
                                        arguments: raw,
                                      );
                                      if ((result == true ||
                                          result is int ||
                                          result is Map) &&
                                          context.mounted) {
                                        context
                                            .read<OperatorVehiclesBloc>()
                                            .add(const OperatorVehiclesFetched());
                                      }
                                    },
                                  ),

                                  if (active)
                                    IconButton(
                                      icon: const Icon(Icons.delete_rounded,
                                          color: Colors.redAccent),
                                      onPressed: () => _onDeleteVehicle(id),
                                    ),
                                ],
                              )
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
}
