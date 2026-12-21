import 'package:flutter/material.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/my_booking_filter_request.dart';
import 'package:intl/intl.dart';

class MyBookingFilterBottomSheet extends StatefulWidget {
  final MyBookingFilterRequest? currentFilter;

  const MyBookingFilterBottomSheet({super.key, this.currentFilter});

  @override
  State<MyBookingFilterBottomSheet> createState() =>
      _MyBookingFilterBottomSheetState();
}

class _MyBookingFilterBottomSheetState
    extends State<MyBookingFilterBottomSheet> {
  late TextEditingController _keywordController;
  late TextEditingController _fromProvinceController;
  late TextEditingController _toProvinceController;
  
  DateTimeRange? _dateRange;

  final _dateFormat = DateFormat('dd/MM/yyyy');

  @override
  void initState() {
    super.initState();
    _keywordController = TextEditingController(
      text: widget.currentFilter?.keyword,
    );
    _fromProvinceController = TextEditingController(
      text: widget.currentFilter?.fromProvince,
    );
    _toProvinceController = TextEditingController(
      text: widget.currentFilter?.toProvince,
    );

    if (widget.currentFilter?.fromDate != null &&
        widget.currentFilter?.toDate != null) {
      _dateRange = DateTimeRange(
        start: DateTime.parse(widget.currentFilter!.fromDate!),
        end: DateTime.parse(widget.currentFilter!.toDate!),
      );
    }
  }

  @override
  void dispose() {
    _keywordController.dispose();
    _fromProvinceController.dispose();
    _toProvinceController.dispose();
    super.dispose();
  }

  Future<void> _selectDateRange() async {
    final picked = await showDateRangePicker(
      context: context,
      firstDate: DateTime(2020),
      lastDate: DateTime.now().add(const Duration(days: 365)),
      initialDateRange: _dateRange,
      builder: (context, child) {
        return Theme(
          data: Theme.of(context).copyWith(
            colorScheme: Theme.of(context).colorScheme,
          ),
          child: child!,
        );
      },
    );

    if (picked != null) {
      setState(() {
        _dateRange = picked;
      });
    }
  }

  void _clearFilters() {
    setState(() {
      _keywordController.clear();
      _fromProvinceController.clear();
      _toProvinceController.clear();
      _dateRange = null;
    });
  }

  void _applyFilters() {
    final filter = MyBookingFilterRequest(
      keyword: _keywordController.text.trim().isEmpty
          ? null
          : _keywordController.text.trim(),
      fromProvince: _fromProvinceController.text.trim().isEmpty
          ? null
          : _fromProvinceController.text.trim(),
      toProvince: _toProvinceController.text.trim().isEmpty
          ? null
          : _toProvinceController.text.trim(),
      fromDate: _dateRange?.start.toIso8601String().split('T').first,
      toDate: _dateRange?.end.toIso8601String().split('T').first,
      status: widget.currentFilter?.status,
    );

    Navigator.pop(context, filter);
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      padding: EdgeInsets.only(
        left: 16,
        right: 16,
        top: 16,
        bottom: MediaQuery.of(context).viewInsets.bottom + 16,
      ),
      decoration: const BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.vertical(top: Radius.circular(20)),
      ),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Header
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(
                'Bộ lọc',
                style: context.textStyle18.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              TextButton(
                onPressed: _clearFilters,
                child: Text(
                  'Xóa tất cả',
                  style: context.textStyle14.copyWith(
                    color: colorScheme.error,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),

          // Keyword Search
          AppTextField(
            controller: _keywordController,
            hintText: 'Tên hành trình, địa điểm...',
            prefixIcon: Icons.search,
          ),
          const SizedBox(height: 16),

          // Date Range
          InkWell(
            onTap: _selectDateRange,
            borderRadius: BorderRadius.circular(12),
            child: Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                border: Border.all(color: AppColor.gray130),
                borderRadius: BorderRadius.circular(12),
                color: AppColor.gray100,
              ),
              child: Row(
                children: [
                  Icon(Icons.calendar_today, color: AppColor.gray600),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Text(
                      _dateRange == null
                          ? 'Chọn khoảng thời gian'
                          : '${_dateFormat.format(_dateRange!.start)} - ${_dateFormat.format(_dateRange!.end)}',
                      style: context.textStyle14.copyWith(
                        color: _dateRange == null
                            ? AppColor.gray600
                            : Colors.black87,
                      ),
                    ),
                  ),
                  if (_dateRange != null)
                    IconButton(
                      icon: const Icon(Icons.clear, size: 20),
                      onPressed: () {
                        setState(() {
                          _dateRange = null;
                        });
                      },
                    ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),

          // From Province
          AppTextField(
            controller: _fromProvinceController,
            hintText: 'VD: Hà Nội',
            prefixIcon: Icons.location_on_outlined,
          ),
          const SizedBox(height: 16),

          // To Province
          AppTextField(
            controller: _toProvinceController,
            hintText: 'VD: Hồ Chí Minh',
            prefixIcon: Icons.location_on,
          ),
          const SizedBox(height: 24),

          // Action Buttons
          Row(
            children: [
              Expanded(
                child: AppButton(
                  label: 'Hủy',
                  type: AppButtonType.outline,
                  onPressed: () => Navigator.pop(context),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: AppButton(
                  label: 'Áp dụng',
                  type: AppButtonType.primary,
                  onPressed: _applyFilters,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}