import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';

import '../../../common/di/injector.dart';
import '../repositories/operator_repository.dart';
import 'bloc/operator_trip_detail_bloc.dart';
import 'bloc/operator_trip_detail_event.dart';
import 'bloc/operator_trip_detail_state.dart';

class OperatorTripDetailScreen extends StatelessWidget {
  final int tripId;
  final String routeTitle;

  const OperatorTripDetailScreen({
    super.key,
    required this.tripId,
    required this.routeTitle,
  });

  bool _parseBool(dynamic v, {bool defaultValue = false}) {
    if (v == null) return defaultValue;
    if (v is bool) return v;
    if (v is num) return v != 0;
    final s = v.toString().trim().toLowerCase();
    if (s == 'true' || s == '1' || s == 'yes') return true;
    if (s == 'false' || s == '0' || s == 'no') return false;
    return defaultValue;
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


  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final moneyFmt = NumberFormat('#,###');

    return BlocProvider(
      create: (_) => OperatorTripDetailBloc(getIt<OperatorRepository>())
        ..add(OperatorTripDetailFetched(tripId)),
      child: Scaffold(
        backgroundColor: colorScheme.surface,
        appBar: AppBar(
          title: Text(
            "Chi tiết chuyến xe",
            style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
          ),
          centerTitle: true,
          backgroundColor: colorScheme.surface,
          elevation: 0,
        ),
        body: BlocBuilder<OperatorTripDetailBloc, OperatorTripDetailState>(
          builder: (context, state) {
            if (state.status == OperatorTripDetailStatus.loading ||
                state.status == OperatorTripDetailStatus.initial) {
              return const Center(child: CircularProgressIndicator());
            }

            if (state.status == OperatorTripDetailStatus.failure) {
              return Center(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Text(
                    'Lỗi tải chi tiết: ${state.error ?? 'unknown'}',
                    style: context.textStyle14.copyWith(color: Colors.redAccent),
                  ),
                ),
              );
            }

            final detail = state.detail;
            final raw = detail?.raw ?? const <String, dynamic>{};
            final operator = detail?.operatorData ?? const <String, dynamic>{};

            final tripCode = (raw['tripCode'] ?? routeTitle).toString();

            final dep = _tryParseDate(raw['departureTime'])?.toLocal();
            final arr = _tryParseDate(raw['arrivalTime'])?.toLocal();

            final departureText =
            dep == null ? '---' : DateFormat('HH:mm - dd/MM/yyyy').format(dep);
            final arrivalText =
            arr == null ? '---' : DateFormat('HH:mm - dd/MM/yyyy').format(arr);

            final basePrice = (raw['basePrice'] ?? 0) as num;
            final totalSeats = (raw['totalSeats'] ?? 0) as num;
            final availableSeats = (raw['availableSeats'] ?? 0) as num;
            final bookedSeats =
            (totalSeats - availableSeats).clamp(0, totalSeats);

            final apiStatus = (raw['status'] ?? 'SCHEDULED').toString().toUpperCase();
            final statusText = apiStatus == 'CANCELLED' ? 'Ngưng hoạt động' : 'Hoạt động';


            final revenue = bookedSeats * basePrice;

            return SingleChildScrollView(
              padding: const EdgeInsets.all(16),
              child: Column(
                children: [
                  Container(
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
                        Text(
                          tripCode,
                          style: context.textStyle18.copyWith(
                            fontWeight: FontWeight.w700,
                            color: colorScheme.primary,
                          ),
                        ),
                        const SizedBox(height: 6),
                        _buildInfoRow(
                          context,
                          Icons.schedule_rounded,
                          "Khởi hành: $departureText",
                        ),
                        _buildInfoRow(
                          context,
                          Icons.timelapse_rounded,
                          "Dự kiến đến: $arrivalText",
                        ),
                        const SizedBox(height: 8),
                        _buildStatusBadge(context, statusText),
                      ],
                    ),
                  ),
                  const SizedBox(height: 20),

                  _buildSectionHeader(context, "Nhà xe (operator)"),
                  Container(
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
                      children: [
                        _buildInfoRow(
                          context,
                          Icons.business_rounded,
                          "Tên: ${(operator['name'] ?? '---').toString()}",
                        ),
                        _buildInfoRow(
                          context,
                          Icons.phone_rounded,
                          "SĐT: ${(operator['phone'] ?? '---').toString()}",
                        ),
                        _buildInfoRow(
                          context,
                          Icons.location_on_rounded,
                          "Địa chỉ: ${(operator['address'] ?? '---').toString()}",
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 20),

                  _buildSectionHeader(context, "Doanh thu & vé"),
                  Container(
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
                      children: [
                        _buildInfoRow(
                          context,
                          Icons.confirmation_num_rounded,
                          "Đã đặt: ${bookedSeats.toInt()} / ${totalSeats.toInt()} ghế",
                        ),
                        _buildInfoRow(
                          context,
                          Icons.attach_money_rounded,
                          "Giá vé: \$ ${moneyFmt.format(basePrice)}",
                        ),
                        _buildInfoRow(
                          context,
                          Icons.trending_up_rounded,
                          "Doanh thu tạm tính: \$ ${moneyFmt.format(revenue)}",
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 32),

                  AppButton(
                    label: "Xem danh sách vé",
                    type: AppButtonType.primary,
                    onPressed: () {
                      Navigator.pushNamed(
                        context,
                        AppRouter.operatorTripBooking,
                        arguments: {
                          'tripId': tripId,
                          'routeTitle': tripCode,
                        },
                      );
                    },
                  ),
                  const SizedBox(height: 24),
                ],
              ),
            );
          },
        ),
      ),
    );
  }

  Widget _buildSectionHeader(BuildContext context, String title) {
    return Align(
      alignment: Alignment.centerLeft,
      child: Padding(
        padding: const EdgeInsets.only(bottom: 8),
        child: Text(
          title,
          style: context.textStyle16.copyWith(
            fontWeight: FontWeight.w700,
            color: Colors.grey[800],
          ),
        ),
      ),
    );
  }

  Widget _buildInfoRow(BuildContext context, IconData icon, String text) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Row(
        children: [
          Icon(icon, size: 18, color: Colors.grey[700]),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              text,
              style: context.textStyle14.copyWith(color: Colors.grey[800]),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildStatusBadge(BuildContext context, String status) {
    Color color;
    switch (status) {
      case 'Hoạt động':
        color = Colors.green;
        break;
      case 'Ngưng hoạt động':
        color = Colors.orange;
        break;
      default:
        color = Colors.grey;
    }

    return Container(
      margin: const EdgeInsets.only(top: 6),
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(
        color: color.withValues(alpha: 0.1),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Text(
        status,
        style: context.textStyle12.copyWith(
          color: color,
          fontWeight: FontWeight.w600,
        ),
      ),
    );
  }
}
