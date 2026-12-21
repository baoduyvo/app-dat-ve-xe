import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';

import '../../../common/di/injector.dart';
import '../models/operator_route.dart';
import '../models/operator_vehicle.dart';
import '../models/request/operator_trip_payload.dart';
import '../repositories/operator_repository.dart';
import 'bloc/operator_trip_detail_bloc.dart';
import 'bloc/operator_trip_detail_event.dart';
import 'bloc/operator_trip_detail_state.dart';

class OperatorTripFormScreen extends StatefulWidget {
  final Map<String, dynamic>? existingTrip;

  const OperatorTripFormScreen({super.key, this.existingTrip});

  @override
  State<OperatorTripFormScreen> createState() => _OperatorTripFormScreenState();
}

class _OperatorTripFormScreenState extends State<OperatorTripFormScreen> {
  final _formKey = GlobalKey<FormState>();

  final TextEditingController _tripCodeController = TextEditingController();
  final TextEditingController _departureDateController = TextEditingController();
  final TextEditingController _departureTimeController = TextEditingController();
  final TextEditingController _arrivalDateController = TextEditingController();
  final TextEditingController _arrivalTimeController = TextEditingController();
  final TextEditingController _seatCountController = TextEditingController();
  final TextEditingController _priceController = TextEditingController();
  final TextEditingController _statusController = TextEditingController();

  int? _editingTripId;

  // dropdown selection
  int? _selectedRouteId;
  int? _selectedVehicleId;

  // cache for dropdown display
  List<OperatorRoute> _routes = const [];
  List<OperatorVehicle> _vehicles = const [];

  bool get _isEditing => _editingTripId != null;

  @override
  void initState() {
    super.initState();

    // default status
    _statusController.text = 'SCHEDULED';

    if (widget.existingTrip != null) {
      final t = widget.existingTrip!;
      _editingTripId = (t['id'] as num?)?.toInt();

      _tripCodeController.text = (t['tripCode'] ?? '').toString();

      final dep = _tryParseDate(t['departureTime']);
      final arr = _tryParseDate(t['arrivalTime']);

      if (dep != null) {
        _departureDateController.text =
            DateFormat('dd/MM/yyyy').format(dep.toLocal());
        _departureTimeController.text =
            DateFormat('HH:mm').format(dep.toLocal());
      }
      if (arr != null) {
        _arrivalDateController.text =
            DateFormat('dd/MM/yyyy').format(arr.toLocal());
        _arrivalTimeController.text =
            DateFormat('HH:mm').format(arr.toLocal());
      }

      _seatCountController.text = (t['totalSeats'] ?? '').toString();
      _priceController.text = (t['basePrice'] ?? '').toString();

      // giữ lại giá trị cũ (dùng cho payload update)
      _selectedVehicleId = (t['vehicleId'] as num?)?.toInt();
      _selectedRouteId = (t['routeId'] as num?)?.toInt();

      _statusController.text = (t['status'] ?? 'SCHEDULED').toString();
    }

    WidgetsBinding.instance.addPostFrameCallback((_) async {
      await _loadRoutesAndVehicles();
    });
  }

  Future<void> _loadRoutesAndVehicles() async {
    try {
      final repo = getIt<OperatorRepository>();

      final routesRes = await repo.getRoutes(page: 0, size: 100);
      final vehiclesRes = await repo.getVehicles();

      setState(() {
        _routes = routesRes.routes ?? const [];
        _vehicles = vehiclesRes.vehicles ?? const [];
      });

      if (_selectedVehicleId != null) {
        _applyVehicleSeatsById(_selectedVehicleId!);
      }
    } catch (_) {
      // ignore
    }
  }

  @override
  void dispose() {
    _tripCodeController.dispose();
    _departureDateController.dispose();
    _departureTimeController.dispose();
    _arrivalDateController.dispose();
    _arrivalTimeController.dispose();
    _seatCountController.dispose();
    _priceController.dispose();
    _statusController.dispose();
    super.dispose();
  }

  DateTime? _tryParseDate(dynamic v) {
    if (v == null) return null;
    if (v is DateTime) return v;
    final s = v.toString();
    try {
      return DateTime.parse(s);
    } catch (_) {
      return null;
    }
  }

  Future<void> _pickDate(TextEditingController controller,
      {DateTime? firstDate}) async {
    final now = DateTime.now();
    final picked = await showDatePicker(
      context: context,
      firstDate: firstDate ?? DateTime(now.year, now.month, now.day),
      lastDate: now.add(const Duration(days: 365 * 3)),
      initialDate: firstDate ?? DateTime(now.year, now.month, now.day),
    );
    if (picked != null) {
      controller.text = DateFormat('dd/MM/yyyy').format(picked);
      setState(() {});
    }
  }

  Future<void> _pickTime(TextEditingController controller) async {
    final picked = await showTimePicker(
      context: context,
      initialTime: TimeOfDay.now(),
    );
    if (picked != null && mounted) {
      final hh = picked.hour.toString().padLeft(2, '0');
      final mm = picked.minute.toString().padLeft(2, '0');
      controller.text = '$hh:$mm';
      setState(() {});
    }
  }

  DateTime _buildLocalDateTime(String dateDDMMYYYY, String timeHHmm) {
    final date = DateFormat('dd/MM/yyyy').parseStrict(dateDDMMYYYY);
    final time = DateFormat('HH:mm').parseStrict(timeHHmm);
    return DateTime(date.year, date.month, date.day, time.hour, time.minute);
  }

  String _toIsoUtc(String dateDDMMYYYY, String timeHHmm) {
    final local = _buildLocalDateTime(dateDDMMYYYY, timeHHmm);
    return local.toUtc().toIso8601String();
  }

  // ✅ enforce (chỉ dùng cho CREATE)
  String? _validateDateTimeRules() {
    final depDate = _departureDateController.text.trim();
    final depTime = _departureTimeController.text.trim();
    final arrDate = _arrivalDateController.text.trim();
    final arrTime = _arrivalTimeController.text.trim();

    if (depDate.isEmpty || depTime.isEmpty || arrDate.isEmpty || arrTime.isEmpty) {
      return "Vui lòng chọn đủ ngày/giờ";
    }

    DateTime dep;
    DateTime arr;

    try {
      dep = _buildLocalDateTime(depDate, depTime);
      arr = _buildLocalDateTime(arrDate, arrTime);
    } catch (_) {
      return "Ngày/giờ không hợp lệ";
    }

    final now = DateTime.now();
    if (dep.isBefore(now.subtract(const Duration(minutes: 1)))) {
      return "Giờ khởi hành không được ở quá khứ";
    }

    if (arr.isBefore(dep)) {
      return "Giờ đến không được nhỏ hơn giờ khởi hành";
    }

    return null;
  }

  void _applyVehicleSeatsById(int vehicleId) {
    final found = _vehicles.firstWhere(
          (v) => (v.id ?? v.raw?['id']) == vehicleId,
      orElse: () => OperatorVehicle(raw: const {}),
    );

    final raw = found.raw ?? const <String, dynamic>{};
    final totalSeats =
    (found.totalSeats ?? (raw['totalSeats'] as num?)?.toInt());

    if (totalSeats != null && totalSeats > 0) {
      _seatCountController.text = totalSeats.toString();
    }
  }

  int _parseMoneyToInt(String s) {
    final cleaned = s.replaceAll(RegExp(r'[^0-9]'), '');
    return int.tryParse(cleaned) ?? 0;
  }

  OperatorTripPayload _buildPayload() {
    final tripCode = _tripCodeController.text.trim();

    final totalSeats = int.tryParse(_seatCountController.text.trim()) ?? 0;
    final basePrice = _parseMoneyToInt(_priceController.text.trim());

    final departureIso = _toIsoUtc(
      _departureDateController.text.trim(),
      _departureTimeController.text.trim(),
    );
    final arrivalIso = _toIsoUtc(
      _arrivalDateController.text.trim(),
      _arrivalTimeController.text.trim(),
    );

    return OperatorTripPayload(
      tripCode: tripCode,
      departureTime: departureIso,
      arrivalTime: arrivalIso,
      basePrice: basePrice,
      totalSeats: totalSeats,
      availableSeats: totalSeats,
      status: _statusController.text.trim().isEmpty
          ? 'SCHEDULED'
          : _statusController.text.trim(),
      published: true,
      vehicleId: _selectedVehicleId ?? 0,
      routeId: _selectedRouteId ?? 0,
    );
  }

  void _submit(BuildContext context) {
    if (!(_formKey.currentState?.validate() ?? false)) return;

    if (!_isEditing) {
      final dtError = _validateDateTimeRules();
      if (dtError != null) {
        ScaffoldMessenger.of(context)
            .showSnackBar(SnackBar(content: Text(dtError)));
        return;
      }

      if ((_selectedRouteId ?? 0) <= 0) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text("Vui lòng chọn tuyến đường")),
        );
        return;
      }
      if ((_selectedVehicleId ?? 0) <= 0) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text("Vui lòng chọn xe")),
        );
        return;
      }
    }

    final payload = _buildPayload();
    final bloc = context.read<OperatorTripDetailBloc>();

    if (_isEditing) {
      bloc.add(OperatorTripUpdated(id: _editingTripId!, payload: payload));
    } else {
      // ✅ CREATE: status mặc định SCHEDULED (ẩn UI nhưng payload vẫn có)
      _statusController.text = 'SCHEDULED';
      bloc.add(OperatorTripCreated(payload));
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return BlocProvider(
      create: (_) => OperatorTripDetailBloc(getIt<OperatorRepository>()),
      child: BlocConsumer<OperatorTripDetailBloc, OperatorTripDetailState>(
        listener: (context, state) {
          if (state.status == OperatorTripDetailStatus.failure) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(content: Text(state.error ?? 'Có lỗi xảy ra')),
            );
          }

          if (state.justSaved == true) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content: Text(_isEditing ? 'Cập nhật thành công' : 'Tạo chuyến thành công'),
              ),
            );
            context
                .read<OperatorTripDetailBloc>()
                .add(const OperatorTripDetailFlagsCleared());
            Navigator.pop(context, true);
          }
        },
        builder: (context, state) {
          final isSaving = state.status == OperatorTripDetailStatus.saving;

          return Scaffold(
            backgroundColor: colorScheme.surface,
            appBar: AppBar(
              title: Text(
                _isEditing ? "Chỉnh sửa chuyến" : "Tạo chuyến mới",
                style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
              ),
              backgroundColor: colorScheme.surface,
              centerTitle: true,
              elevation: 0,
            ),
            body: SingleChildScrollView(
              padding: const EdgeInsets.all(16),
              child: Form(
                key: _formKey,
                child: Column(
                  children: [
                    _buildTextField(
                      "Mã chuyến (tripCode)",
                      _tripCodeController,
                      readOnly: _isEditing,
                    ),

                    if (!_isEditing) ...[
                      Padding(
                        padding: const EdgeInsets.only(bottom: 14),
                        child: DropdownButtonFormField<int>(
                          value: _selectedRouteId,
                          items: _routes.map((r) {
                            final raw = r.raw ?? const <String, dynamic>{};
                            final id = (r.id ?? raw['id'] ?? 0) as int;
                            final name = (r.name ?? raw['name'] ?? '---').toString();
                            return DropdownMenuItem<int>(
                              value: id,
                              child: Text(name, overflow: TextOverflow.ellipsis),
                            );
                          }).toList(),
                          onChanged: (v) => setState(() => _selectedRouteId = v),
                          validator: (v) =>
                          (v == null || v <= 0) ? "Vui lòng chọn tuyến đường" : null,
                          decoration: InputDecoration(
                            labelText: "Tuyến đường (route)",
                            contentPadding:
                            const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
                            border: OutlineInputBorder(
                              borderRadius: BorderRadius.circular(12),
                              borderSide: BorderSide(color: Colors.grey[300]!),
                            ),
                          ),
                        ),
                      ),
                      Padding(
                        padding: const EdgeInsets.only(bottom: 14),
                        child: DropdownButtonFormField<int>(
                          value: _selectedVehicleId,
                          items: _vehicles
                              .where((v) => (v.raw?['active'] ?? true) == true)
                              .map((v) {
                            final raw = v.raw ?? const <String, dynamic>{};
                            final id = (v.id ?? raw['id'] ?? 0) as int;
                            final plate =
                            (v.plateNumber ?? raw['plateNumber'] ?? '---').toString();
                            return DropdownMenuItem<int>(
                              value: id,
                              child: Text(plate, overflow: TextOverflow.ellipsis),
                            );
                          }).toList(),
                          onChanged: (v) {
                            setState(() => _selectedVehicleId = v);
                            if (v != null) _applyVehicleSeatsById(v);
                          },
                          validator: (v) => (v == null || v <= 0) ? "Vui lòng chọn xe" : null,
                          decoration: InputDecoration(
                            labelText: "Xe (biển số)",
                            contentPadding:
                            const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
                            border: OutlineInputBorder(
                              borderRadius: BorderRadius.circular(12),
                              borderSide: BorderSide(color: Colors.grey[300]!),
                            ),
                          ),
                        ),
                      ),
                    ],

                    Row(
                      children: [
                        Expanded(
                          child: _buildTextField(
                            "Ngày khởi hành",
                            _departureDateController,
                            readOnly: true,
                            onTap: _isEditing ? null : () => _pickDate(_departureDateController),
                            suffix: const Icon(Icons.calendar_today, size: 18),
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: _buildTextField(
                            "Giờ khởi hành (HH:mm)",
                            _departureTimeController,
                            readOnly: true,
                            onTap: _isEditing ? null : () => _pickTime(_departureTimeController),
                            suffix: const Icon(Icons.access_time, size: 18),
                          ),
                        ),
                      ],
                    ),

                    Row(
                      children: [
                        Expanded(
                          child: _buildTextField(
                            "Ngày đến",
                            _arrivalDateController,
                            readOnly: true,
                            onTap: _isEditing
                                ? null
                                : () => _pickDate(
                              _arrivalDateController,
                              firstDate: DateTime.now(),
                            ),
                            suffix: const Icon(Icons.calendar_today, size: 18),
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: _buildTextField(
                            "Giờ đến (HH:mm)",
                            _arrivalTimeController,
                            readOnly: true,
                            onTap: _isEditing ? null : () => _pickTime(_arrivalTimeController),
                            suffix: const Icon(Icons.access_time, size: 18),
                          ),
                        ),
                      ],
                    ),

                    Row(
                      children: [
                        Expanded(
                          child: _buildTextField(
                            "Số ghế",
                            _seatCountController,
                            readOnly: true,
                            keyboardType: TextInputType.number,
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: _buildTextField(
                            "Giá vé",
                            _priceController,
                            keyboardType: TextInputType.number,
                            validator: (v) {
                              if (v == null || v.trim().isEmpty) return "Không được để trống";
                              final n = _parseMoneyToInt(v.trim());
                              if (n <= 0) return "Giá vé phải > 0";
                              return null;
                            },
                          ),
                        ),
                      ],
                    ),

                    // ✅ CHỈ EDIT mới cho chỉnh status
                    if (_isEditing)
                      Padding(
                        padding: const EdgeInsets.only(bottom: 14),
                        child: DropdownButtonFormField<String>(
                          value: (_statusController.text.isEmpty)
                              ? 'SCHEDULED'
                              : _statusController.text,
                          items: const [
                            DropdownMenuItem(value: 'SCHEDULED', child: Text('SCHEDULED')),
                            DropdownMenuItem(value: 'COMPLETED', child: Text('COMPLETED')),
                            DropdownMenuItem(value: 'CANCELLED', child: Text('CANCELLED')),
                          ],
                          onChanged: (v) =>
                              setState(() => _statusController.text = v ?? 'SCHEDULED'),
                          decoration: InputDecoration(
                            labelText: "Trạng thái (status)",
                            contentPadding:
                            const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
                            border: OutlineInputBorder(
                              borderRadius: BorderRadius.circular(12),
                              borderSide: BorderSide(color: Colors.grey[300]!),
                            ),
                          ),
                        ),
                      ),

                    const SizedBox(height: 24),

                    AppButton(
                      label: isSaving ? "Đang lưu..." : "Lưu chuyến",
                      type: AppButtonType.primary,
                      onPressed: isSaving ? null : () => _submit(context),
                    ),
                    const SizedBox(height: 16),
                  ],
                ),
              ),
            ),
          );
        },
      ),
    );
  }

  Widget _buildTextField(
      String label,
      TextEditingController controller, {
        bool readOnly = false,
        TextInputType keyboardType = TextInputType.text,
        Widget? suffix,
        VoidCallback? onTap,
        String? Function(String?)? validator,
      }) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 14),
      child: TextFormField(
        controller: controller,
        readOnly: readOnly,
        onTap: onTap,
        keyboardType: keyboardType,
        validator: validator ??
                (v) => (v == null || v.isEmpty) ? "Không được để trống" : null,
        decoration: InputDecoration(
          labelText: label,
          suffixIcon: suffix,
          contentPadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
          border: OutlineInputBorder(
            borderRadius: BorderRadius.circular(12),
            borderSide: BorderSide(color: Colors.grey[300]!),
          ),
          focusedBorder: OutlineInputBorder(
            borderRadius: BorderRadius.circular(12),
            borderSide: BorderSide(color: Theme.of(context).colorScheme.primary),
          ),
        ),
      ),
    );
  }
}
