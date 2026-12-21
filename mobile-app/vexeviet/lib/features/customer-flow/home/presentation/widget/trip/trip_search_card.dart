import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/trip_search_request.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';

class TripSearchCard extends StatefulWidget {
  final TripSearchRequest request;

  const TripSearchCard({super.key, required this.request});

  @override
  State<TripSearchCard> createState() => _TripSearchCardState();
}

class _TripSearchCardState extends State<TripSearchCard> {
  final _selectedDateController = TextEditingController();
  DateTime? _startDate;
  DateTime? _endDate;

  @override
  void initState() {
    if (widget.request.fromDate == null || widget.request.toDate == null) return;

    _startDate = widget.request.fromDate != null
        ? DateFormat('yyyy-MM-dd').parse(widget.request.fromDate!)
        : null;
    _endDate = widget.request.toDate != null
        ? DateFormat('yyyy-MM-dd').parse(widget.request.toDate!)
        : null;
    _selectedDateController.text =
        '${_startDate?.day}/${_startDate?.month}/${_startDate?.year} - ${_endDate?.day}/${_endDate?.month}/${_endDate?.year}';
    super.initState();
  }

  @override
  void dispose() {
    _selectedDateController.dispose();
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
    String fromProvince = widget.request.fromProvince ?? '';
    String totoProvince = widget.request.toProvince ?? '';

    final from = fromProvince.isEmpty ? null : fromProvince;
    final to = totoProvince.isEmpty ? null : totoProvince;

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

    context.read<BookingTicketBloc>().add(SearchTripEvent(request));
  }

  @override
  Widget build(BuildContext context) {
    final dateStr = DateFormat(
      'dd/MM/yyyy',
    ).format(_startDate ?? DateTime.now());
    final endDateStr = DateFormat(
      'dd/MM/yyyy',
    ).format(_endDate ?? DateTime.now().add(const Duration(days: 1)));

    return Column(
      children: [
        if (widget.request.fromProvince?.isNotEmpty == true &&
            widget.request.toProvince?.isNotEmpty == true) ...[
          RichText(
            text: TextSpan(
              text: 'Tuyến ',
              style: context.textStyle16.copyWith(color: AppColor.darkText),
              children: [
                TextSpan(
                  text: widget.request.fromProvince,
                  style: context.textStyle16.copyWith(
                    color: AppColor.primary,
                    fontWeight: FontWeight.bold,
                  ),
                ),
                TextSpan(
                  text: ' đến ',
                  style: context.textStyle16.copyWith(color: AppColor.darkText),
                ),
                TextSpan(
                  text: widget.request.toProvince,
                  style: context.textStyle16.copyWith(
                    color: AppColor.primary,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
        ],
        Container(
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
                label: "Tìm kiếm",
                onPressed: _onTripSearch,
                type: AppButtonType.primary,
              ),
            ],
          ),
        ),
      ],
    );
  }
}
