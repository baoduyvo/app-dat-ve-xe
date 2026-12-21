import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/search_location_type.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/trip_search_request.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/home/location_search_input.dart';

class HomeSearchCard extends StatefulWidget {
  const HomeSearchCard({super.key});

  @override
  State<HomeSearchCard> createState() => _HomeSearchCardState();
}

class _HomeSearchCardState extends State<HomeSearchCard> {
  final _fromController = TextEditingController();
  final _toController = TextEditingController();

  final _selectedDateController = TextEditingController();
  DateTime? _startDate;
  DateTime? _endDate;

  @override
  void dispose() {
    _fromController.dispose();
    _toController.dispose();
    super.dispose();
  }

  void _selectDate() async {
    final picked = await showDateRangePicker(
      context: context,
      firstDate: DateTime.now(),
      lastDate: DateTime.now().add(const Duration(days: 365)),
      builder: (__, child) {
        return Theme(
          data: Theme.of(context).copyWith(
            colorScheme: ColorScheme.light(
              primary: Theme.of(context).colorScheme.primary,
            ),
          ),
          child: child!,
        );
      },
    );

    if (picked == null) return;

    setState(() {
      _startDate = picked.start;
      _endDate = picked.end;

      final startStr = DateFormat('dd/MM/yyyy').format(_startDate!);
      final endStr = DateFormat('dd/MM/yyyy').format(_endDate!);

      _selectedDateController.text = '$startStr - $endStr';
    });
  }

  void _onTripSearch() {
    final from = _fromController.text.trim();
    final to = _toController.text.trim();

    final startDateStr = _startDate != null
        ? DateFormat('yyyy-MM-dd').format(_startDate!)
        : null;
    final endDateStr = _endDate != null
        ? DateFormat('yyyy-MM-dd').format(_endDate!)
        : null;

    final request = TripSearchRequest(
      fromProvince: from,
      toProvince: to,
      fromDate: startDateStr,
      toDate: endDateStr,
    );

    Navigator.pushNamed(context, AppRouter.tripSearch, arguments: request);
  }

  @override
  Widget build(BuildContext context) {
    final dateStr = DateFormat(
      'dd/MM/yyyy',
    ).format(_startDate ?? DateTime.now());
    final endDateStr = DateFormat(
      'dd/MM/yyyy',
    ).format(_endDate ?? DateTime.now().add(const Duration(days: 1)));

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.05),
            blurRadius: 12,
            offset: const Offset(0, 6),
          ),
        ],
      ),
      child: Column(
        children: [
          LocationSearchInput(
            label: "Đi từ",
            hint: "TP. Hồ Chí Minh",
            controller: _fromController,
            searchType: SearchLocationType.from,
          ),
          const SizedBox(height: 16),
          LocationSearchInput(
            label: "Đến",
            hint: "Hà Nội",
            controller: _toController,
            searchType: SearchLocationType.to,
          ),
          const SizedBox(height: 16),
          AppTextField(
            onTap: _selectDate,
            label: "Ngày đi",
            hintText: '$dateStr - $endDateStr',
            controller: _selectedDateController,
            readOnly: true,
            prefixIcon: Icons.calendar_today_outlined,
            suffixIcon: _selectedDateController.text.isEmpty
                ? null
                : Icons.close,
            suffixIconOnPressed: () {
              _selectedDateController.clear();
              setState(() {
                _startDate = null;
                _endDate = null;
              });
            },
          ),
          const SizedBox(height: 20),
          AppButton(
            label: "Tìm chuyến",
            onPressed: _onTripSearch,
            type: AppButtonType.primary,
          ),
        ],
      ),
    );
  }
}
