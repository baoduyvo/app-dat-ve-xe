import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';

import '../../../common/di/injector.dart';
import '../models/request/operator_vehicle_payload.dart';
import '../models/vehicle_option.dart';
import '../repositories/operator_repository.dart';
import 'bloc/operator_vehicle_detail_bloc.dart';
import 'bloc/operator_vehicle_detail_event.dart';
import 'bloc/operator_vehicle_detail_state.dart';

class OperatorVehicleFormScreen extends StatefulWidget {
  final Map<String, dynamic>? existingVehicle;

  const OperatorVehicleFormScreen({super.key, this.existingVehicle});

  @override
  State<OperatorVehicleFormScreen> createState() =>
      _OperatorVehicleFormScreenState();
}

class _OperatorVehicleFormScreenState extends State<OperatorVehicleFormScreen> {
  final _formKey = GlobalKey<FormState>();

  final _plateController = TextEditingController();
  final _typeController = TextEditingController(text: 'Bus');
  final _brandController = TextEditingController();
  final _modelController = TextEditingController();
  final _yearController =
  TextEditingController(text: DateFormat('yyyy').format(DateTime.now()));
  final _totalSeatsController = TextEditingController();
  final _floorCountController = TextEditingController();

  bool _wifi = true;
  bool _ac = true;

  // ✅ tạo mới mặc định active = true, và sẽ KHÔNG hiển thị switch khi create
  bool _active = true;

  int? _editingId;

  List<VehicleOption> _options = const [];
  VehicleOption? _selectedOption;

  bool get _isEditing => _editingId != null;

  OperatorRepository get _repo => getIt<OperatorRepository>();

  @override
  void initState() {
    super.initState();

    final ex = widget.existingVehicle;
    if (ex != null) {
      _editingId =
          (ex['id'] as num?)?.toInt() ?? (ex['vehicleId'] as num?)?.toInt();
      _plateController.text = (ex['plateNumber'] ?? '').toString();
      _typeController.text = (ex['vehicleType'] ?? 'Bus').toString();
      _brandController.text = (ex['brand'] ?? '').toString();
      _modelController.text = (ex['model'] ?? '').toString();

      final y = ex['manufactureYear'];
      if (y != null) _yearController.text = y.toString();

      final ts = ex['totalSeats'];
      if (ts != null) _totalSeatsController.text = ts.toString();

      final fc = ex['floorCount'];
      if (fc != null) _floorCountController.text = fc.toString();

      final a = ex['active'];
      if (a is bool) _active = a;
    }

    _loadOptions();
  }

  Future<void> _loadOptions() async {
    try {
      final list = await _repo.getVehicleOptions();
      if (!mounted) return;
      setState(() => _options = list);

      // create: pick default option
      if (!_isEditing && list.isNotEmpty) {
        _applyOption(list.first);
      }
    } catch (_) {
      // ignore
    }
  }

  void _applyOption(VehicleOption opt) {
    setState(() {
      _selectedOption = opt;
      _totalSeatsController.text = opt.totalSeats.toString();
      _floorCountController.text = opt.floorCount.toString();
    });
  }

  @override
  void dispose() {
    _plateController.dispose();
    _typeController.dispose();
    _brandController.dispose();
    _modelController.dispose();
    _yearController.dispose();
    _totalSeatsController.dispose();
    _floorCountController.dispose();
    super.dispose();
  }

  OperatorVehiclePayload _buildPayload({required bool includeOptionId}) {
    final year = int.tryParse(_yearController.text.trim()) ?? DateTime.now().year;
    final totalSeats = int.tryParse(_totalSeatsController.text.trim()) ?? 0;
    final floorCount = int.tryParse(_floorCountController.text.trim()) ?? 1;

    return OperatorVehiclePayload(
      plateNumber: _plateController.text.trim(),
      vehicleType: _typeController.text.trim().isEmpty
          ? 'Bus'
          : _typeController.text.trim(),
      brand: _brandController.text.trim(),
      model: _modelController.text.trim(),
      manufactureYear: year,
      totalSeats: totalSeats,
      floorCount: floorCount,
      amenities: {'wifi': _wifi, 'ac': _ac},
      seatMapConfig: <String, String>{},
      active: _active, // ✅ create luôn true; edit dùng switch
      optionId: includeOptionId ? _selectedOption?.id : null,
    );
  }

  void _submit(BuildContext context) {
    if (!(_formKey.currentState?.validate() ?? false)) return;

    final bloc = context.read<OperatorVehicleDetailBloc>();

    if (_isEditing) {
      final payload = _buildPayload(includeOptionId: false);
      bloc.add(OperatorVehicleUpdated(id: _editingId!, payload: payload));
    } else {
      if (_selectedOption == null) {
        ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Vui lòng chọn cấu hình xe (option).')),
        );
        return;
      }

      // ✅ tạo mới mặc định active = true (đảm bảo chắc chắn)
      _active = true;

      final payload = _buildPayload(includeOptionId: true);
      bloc.add(OperatorVehicleCreated(payload));
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return BlocProvider(
      create: (_) =>
      OperatorVehicleDetailBloc(_repo).._maybeFetchDetailOnEdit(_editingId),
      child: BlocConsumer<OperatorVehicleDetailBloc, OperatorVehicleDetailState>(
        listener: (context, state) {
          if (state.status == OperatorVehicleDetailStatus.failure) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(content: Text(state.error ?? 'Có lỗi xảy ra')),
            );
          }

          if (state.justSaved == true) {
            ScaffoldMessenger.of(context).showSnackBar(
              SnackBar(
                content:
                Text(_isEditing ? 'Cập nhật xe thành công' : 'Tạo xe thành công'),
              ),
            );
            context
                .read<OperatorVehicleDetailBloc>()
                .add(const OperatorVehicleDetailFlagsCleared());
            Navigator.pop(context, true);
          }

          if (_isEditing &&
              state.detail != null &&
              state.status == OperatorVehicleDetailStatus.success) {
            final d = state.detail!;

            if (_plateController.text.isEmpty) _plateController.text = d.plateNumber ?? '';
            if (_typeController.text.isEmpty) _typeController.text = d.vehicleType ?? 'Bus';
            if (_brandController.text.isEmpty) _brandController.text = d.brand ?? '';
            if (_modelController.text.isEmpty) _modelController.text = d.model ?? '';
            if (_yearController.text.isEmpty && d.manufactureYear != null) {
              _yearController.text = d.manufactureYear.toString();
            }

            if (_totalSeatsController.text.isEmpty && d.totalSeats != null) {
              _totalSeatsController.text = d.totalSeats.toString();
            }
            if (_floorCountController.text.isEmpty && d.floorCount != null) {
              _floorCountController.text = d.floorCount.toString();
            }

            final am = d.amenities ?? const {};
            final wifi = am['wifi'];
            final ac = am['ac'];
            if (wifi is bool) _wifi = wifi;
            if (ac is bool) _ac = ac;

            final active = d.active;
            if (active is bool) _active = active;

            if (mounted) setState(() {});
          }
        },
        builder: (context, state) {
          final isSaving = state.status == OperatorVehicleDetailStatus.saving;
          final isLoading = state.status == OperatorVehicleDetailStatus.loading;

          return Scaffold(
            backgroundColor: colorScheme.surface,
            appBar: AppBar(
              title: Text(
                _isEditing ? "Chỉnh sửa xe" : "Thêm xe mới",
                style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
              ),
              backgroundColor: colorScheme.surface,
              centerTitle: true,
              elevation: 0,
            ),
            body: isLoading
                ? const Center(child: CircularProgressIndicator())
                : SingleChildScrollView(
              padding: const EdgeInsets.all(16),
              child: Form(
                key: _formKey,
                child: Column(
                  children: [
                    if (!_isEditing) _buildOptionDropdown(),

                    _buildTextField(
                      "Biển số xe (plateNumber)",
                      _plateController,
                      validator: (v) => (v == null || v.trim().isEmpty)
                          ? "Không được để trống"
                          : null,
                    ),
                    _buildTextField(
                      "Loại xe (vehicleType)",
                      _typeController,
                      validator: (v) => (v == null || v.trim().isEmpty)
                          ? "Không được để trống"
                          : null,
                    ),
                    _buildTextField(
                      "Hãng (brand)",
                      _brandController,
                      validator: (v) => (v == null || v.trim().isEmpty)
                          ? "Không được để trống"
                          : null,
                    ),
                    _buildTextField(
                      "Dòng xe (model)",
                      _modelController,
                      validator: (v) => (v == null || v.trim().isEmpty)
                          ? "Không được để trống"
                          : null,
                    ),
                    _buildTextField(
                      "Năm sản xuất (manufactureYear)",
                      _yearController,
                      keyboardType: TextInputType.number,
                      validator: (v) {
                        final n = int.tryParse((v ?? '').trim());
                        if (n == null) return "Năm không hợp lệ";
                        if (n < 1980 || n > DateTime.now().year + 1) {
                          return "Năm không hợp lệ";
                        }
                        return null;
                      },
                    ),

                    Row(
                      children: [
                        Expanded(
                          child: _buildTextField(
                            "Tổng ghế (totalSeats)",
                            _totalSeatsController,
                            keyboardType: TextInputType.number,
                            enabled: false,
                            validator: (v) {
                              final n = int.tryParse((v ?? '').trim());
                              if (n == null || n <= 0) return "Phải > 0";
                              return null;
                            },
                          ),
                        ),
                        const SizedBox(width: 12),
                        Expanded(
                          child: _buildTextField(
                            "Số tầng (floorCount)",
                            _floorCountController,
                            keyboardType: TextInputType.number,
                            enabled: false,
                            validator: (v) {
                              final n = int.tryParse((v ?? '').trim());
                              if (n == null || n <= 0) return "Phải > 0";
                              return null;
                            },
                          ),
                        ),
                      ],
                    ),

                    const SizedBox(height: 8),
                    _buildSwitch("Wifi", _wifi, (v) => setState(() => _wifi = v)),
                    _buildSwitch("Điều hòa (AC)", _ac, (v) => setState(() => _ac = v)),

                    // ✅ CHỈ HIỂN THỊ ACTIVE KHI EDIT
                    if (_isEditing)
                      _buildSwitch(
                        "Đang hoạt động (active)",
                        _active,
                            (v) => setState(() => _active = v),
                      ),

                    const SizedBox(height: 20),

                    AppButton(
                      label: isSaving ? "Đang lưu..." : "Lưu xe",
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

  Widget _buildOptionDropdown() {
    return Padding(
      padding: const EdgeInsets.only(bottom: 14),
      child: DropdownButtonFormField<VehicleOption>(
        value: _selectedOption,
        items: _options
            .map(
              (o) => DropdownMenuItem(
            value: o,
            child: Text("${o.name} (${o.totalSeats} ghế)"),
          ),
        )
            .toList(),
        onChanged: (v) {
          if (v == null) return;
          _applyOption(v);
        },
        validator: (v) => v == null ? "Chọn cấu hình xe" : null,
        decoration: InputDecoration(
          labelText: "Cấu hình xe (option)",
          contentPadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
          border: OutlineInputBorder(
            borderRadius: BorderRadius.circular(12),
            borderSide: BorderSide(color: Colors.grey[300]!),
          ),
        ),
      ),
    );
  }

  Widget _buildSwitch(String label, bool value, ValueChanged<bool> onChanged) {
    return SwitchListTile(
      contentPadding: EdgeInsets.zero,
      title: Text(label),
      value: value,
      onChanged: onChanged,
    );
  }

  Widget _buildTextField(
      String label,
      TextEditingController controller, {
        bool enabled = true,
        TextInputType keyboardType = TextInputType.text,
        String? Function(String?)? validator,
      }) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 14),
      child: TextFormField(
        controller: controller,
        enabled: enabled,
        keyboardType: keyboardType,
        validator:
        validator ?? (v) => (v == null || v.isEmpty) ? "Không được để trống" : null,
        decoration: InputDecoration(
          labelText: label,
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

extension _FetchOnEdit on OperatorVehicleDetailBloc {
  void _maybeFetchDetailOnEdit(int? id) {
    if (id != null) add(OperatorVehicleDetailFetched(id));
  }
}
