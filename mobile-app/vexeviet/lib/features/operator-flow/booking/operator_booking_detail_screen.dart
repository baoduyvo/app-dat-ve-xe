import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';

import '../../../common/di/injector.dart';
import '../models/operator_booking_detail.dart';
import '../repositories/operator_repository.dart';
import 'bloc/operator_booking_detail_bloc.dart';
import 'bloc/operator_booking_detail_event.dart';
import 'bloc/operator_booking_detail_state.dart';

class OperatorBookingDetailScreen extends StatelessWidget {
  final int bookingId;

  const OperatorBookingDetailScreen({
    super.key,
    required this.bookingId,
  });

  String _s(String? v, {String fallback = '---'}) {
    if (v == null) return fallback;
    if (v.trim().isEmpty) return fallback;
    return v;
  }

  String _fmtDate(DateTime? dt) {
    final d = dt?.toLocal();
    if (d == null) return '---';
    return DateFormat('HH:mm - dd/MM/yyyy').format(d);
  }

  String _statusText(String status) {
    final s = status.trim().toUpperCase();
    switch (s) {
      case 'CONFIRMED':
        return 'Đã xác nhận';
      case 'PENDING':
        return 'Chờ xác nhận';
      case 'COMPLETED':
        return 'Hoàn thành';
      case 'CANCELLED':
        return 'Đã hủy';
      default:
        return status.isEmpty ? '---' : status;
    }
  }

  Color _statusColor(String status) {
    final s = status.trim().toUpperCase();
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

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;
    final moneyFmt = NumberFormat('#,###');

    return BlocProvider(
      create: (_) => OperatorBookingDetailBloc(getIt<OperatorRepository>())
        ..add(OperatorBookingDetailFetched(bookingId)),
      child: Scaffold(
        backgroundColor: cs.surface,
        appBar: AppBar(
          title: const Text('Chi tiết booking'),
          centerTitle: true,
          backgroundColor: cs.surface,
          elevation: 0,
        ),
        body: BlocBuilder<OperatorBookingDetailBloc, OperatorBookingDetailState>(
          builder: (context, state) {
            if (state.status == OperatorBookingDetailStatus.loading ||
                state.status == OperatorBookingDetailStatus.initial) {
              return const Center(child: CircularProgressIndicator());
            }

            if (state.status == OperatorBookingDetailStatus.failure) {
              return Center(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Text(
                    'Lỗi tải chi tiết: ${state.error ?? 'unknown'}',
                    style: const TextStyle(color: Colors.redAccent),
                  ),
                ),
              );
            }

            final OperatorBookingDetail d = state.detail!;
            final status = _s(d.status, fallback: '');
            final color = _statusColor(status);

            return SingleChildScrollView(
              padding: const EdgeInsets.all(16),
              child: Column(
                children: [
                  _Card(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          _s(d.bookingCode),
                          style: TextStyle(
                            fontSize: 18,
                            fontWeight: FontWeight.w800,
                            color: cs.primary,
                          ),
                        ),
                        const SizedBox(height: 8),
                        _infoRow(Icons.info_outline_rounded, 'Trạng thái: ${_statusText(status)}'),
                        _infoRow(Icons.access_time_rounded, 'Đặt lúc: ${_fmtDate(d.reservedAt)}'),
                        const SizedBox(height: 8),
                        _badge(color, _statusText(status)),
                      ],
                    ),
                  ),

                  const SizedBox(height: 16),

                  _sectionHeader('Hành khách'),
                  _Card(
                    child: Column(
                      children: [
                        _infoRow(Icons.person_rounded, 'Tên: ${_s(d.passengerName)}'),
                        _infoRow(Icons.phone_rounded, 'SĐT: ${_s(d.passengerPhone)}'),
                        _infoRow(Icons.email_rounded, 'Email: ${_s(d.passengerEmail)}'),
                      ],
                    ),
                  ),

                  const SizedBox(height: 16),

                  _sectionHeader('Chuyến xe'),
                  _Card(
                    child: Column(
                      children: [
                        _infoRow(Icons.route_rounded, 'Tuyến: ${_s(d.routeName)}'),
                        _infoRow(Icons.location_on_rounded, 'Đi: ${_s(d.departureLocation)}'),
                        _infoRow(Icons.flag_rounded, 'Đến: ${_s(d.arrivalLocation)}'),
                        _infoRow(Icons.schedule_rounded, 'Khởi hành: ${_fmtDate(d.departureTime)}'),
                        _infoRow(Icons.timelapse_rounded, 'Dự kiến đến: ${_fmtDate(d.arrivalTime)}'),
                      ],
                    ),
                  ),

                  const SizedBox(height: 16),

                  _sectionHeader('Xe'),
                  _Card(
                    child: Column(
                      children: [
                        _infoRow(Icons.directions_bus_rounded, 'Loại xe: ${_s(d.vehicleType)}'),
                        _infoRow(Icons.confirmation_num_rounded, 'Biển số: ${_s(d.licensePlate)}'),
                      ],
                    ),
                  ),

                  const SizedBox(height: 16),

                  _sectionHeader('Vé & thanh toán'),
                  _Card(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        _infoRow(Icons.event_seat_rounded, 'Số ghế: ${d.totalSeats ?? 0}'),
                        _infoRow(
                          Icons.event_seat_outlined,
                          'Ghế: ${d.seatNumbers == null || d.seatNumbers!.isEmpty ? '---' : d.seatNumbers!.join(', ')}',
                        ),
                        _infoRow(Icons.attach_money_rounded, 'Tạm tính: \$ ${moneyFmt.format(d.subtotal ?? 0)}'),
                        _infoRow(Icons.discount_rounded, 'Giảm giá: \$ ${moneyFmt.format(d.discountAmount ?? 0)}'),
                        _infoRow(Icons.paid_rounded, 'Tổng tiền: \$ ${moneyFmt.format(d.totalPrice ?? 0)}'),
                        _infoRow(Icons.payments_rounded, 'Payment status: ${_s(d.paymentStatus)}'),
                      ],
                    ),
                  ),

                  const SizedBox(height: 16),

                  _sectionHeader('Điểm đón/trả'),
                  _Card(
                    child: Column(
                      children: [
                        _infoRow(Icons.location_on_rounded, 'Đón: ${_s(d.pickupPointName)}'),
                        _infoRow(Icons.map_rounded, 'Địa chỉ đón: ${_s(d.pickupPointAddress)}'),
                        _infoRow(Icons.flag_rounded, 'Trả: ${_s(d.dropoffPointName)}'),
                        _infoRow(Icons.map_outlined, 'Địa chỉ trả: ${_s(d.dropoffPointAddress)}'),
                      ],
                    ),
                  ),

                  const SizedBox(height: 16),

                  _sectionHeader('Lịch sử thanh toán'),
                  _Card(
                    child: _buildPayments(d.payments),
                  ),

                  const SizedBox(height: 16),

                  _sectionHeader('Hoàn tiền'),
                  _Card(
                    child: _buildRefund(d.refund),
                  ),

                  const SizedBox(height: 16),

                  _sectionHeader('Ghi chú'),
                  _Card(
                    child: Text(_s(d.notes, fallback: '---')),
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

  Widget _buildPayments(List<PaymentInfo>? payments) {
    if (payments == null || payments.isEmpty) {
      return const Text('Không có lịch sử thanh toán');
    }
    final fmt = NumberFormat('#,###');

    return Column(
      children: payments.map((p) {
        final method = _s(p.paymentMethod);
        final st = _s(p.status);
        final amount = p.amount ?? 0;
        final paidAt = p.paidAt == null ? '---' : DateFormat('HH:mm - dd/MM/yyyy').format(p.paidAt!.toLocal());
        final tx = _s(p.transactionId, fallback: '---');

        return Padding(
          padding: const EdgeInsets.symmetric(vertical: 8),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text('• $method - $st', style: const TextStyle(fontWeight: FontWeight.w800)),
              const SizedBox(height: 4),
              Text('Số tiền: \$ ${fmt.format(amount)}'),
              Text('Mã giao dịch: $tx'),
              Text('Thời gian: $paidAt'),
            ],
          ),
        );
      }).toList(),
    );
  }

  Widget _buildRefund(RefundInfo? refund) {
    if (refund == null) return const Text('Không có hoàn tiền');

    final fmt = NumberFormat('#,###');

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        _infoRow(Icons.money_off_rounded, 'Requested: \$ ${fmt.format(refund.requestedAmount ?? 0)}'),
        _infoRow(Icons.money_rounded, 'Approved: \$ ${fmt.format(refund.approvedAmount ?? 0)}'),
        _infoRow(Icons.receipt_long_rounded, 'Fee: \$ ${fmt.format(refund.cancellationFee ?? 0)}'),
        _infoRow(Icons.info_outline_rounded, 'Status: ${_s(refund.status)}'),
        _infoRow(Icons.note_rounded, 'Reason: ${_s(refund.reason)}'),
        _infoRow(Icons.access_time_rounded, 'Requested at: ${_fmtDate(refund.requestedAt)}'),
        _infoRow(Icons.check_circle_rounded, 'Completed at: ${_fmtDate(refund.completedAt)}'),
      ],
    );
  }

  static Widget _sectionHeader(String title) {
    return Align(
      alignment: Alignment.centerLeft,
      child: Padding(
        padding: const EdgeInsets.only(bottom: 8),
        child: Text(
          title,
          style: const TextStyle(fontSize: 16, fontWeight: FontWeight.w800),
        ),
      ),
    );
  }

  static Widget _infoRow(IconData icon, String text) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Row(
        children: [
          Icon(icon, size: 18, color: Colors.grey),
          const SizedBox(width: 8),
          Expanded(child: Text(text)),
        ],
      ),
    );
  }

  static Widget _badge(Color color, String text) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(
        color: color.withValues(alpha: 0.12),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Text(
        text,
        style: TextStyle(color: color, fontWeight: FontWeight.w700),
      ),
    );
  }
}

class _Card extends StatelessWidget {
  final Widget child;
  const _Card({required this.child});

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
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
      child: child,
    );
  }
}
