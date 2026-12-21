import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:qr_flutter/qr_flutter.dart';
import 'package:vexeviet/common/constants/app_color.dart';
import 'package:vexeviet/common/extensions/format_number_money_ext.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/date_formatter_helper.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/booking_status.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/my_booking_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/bloc/my_booking_bloc.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/widget/cancel_booking_dialog.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/widget/status/my_booking_detail_loading.dart';

class MyBookingDetailScreen extends StatefulWidget {
  final int bookingId;

  const MyBookingDetailScreen({super.key, required this.bookingId});

  @override
  State<MyBookingDetailScreen> createState() => _MyBookingDetailScreenState();
}

class _MyBookingDetailScreenState extends State<MyBookingDetailScreen> {
  @override
  void initState() {
    super.initState();
    context.read<MyBookingBloc>().add(
      GetMyBookingDetailEvent(widget.bookingId),
    );
  }

  void _showCancelDialog() {
    showDialog(
      context: context,
      builder: (__) => BlocProvider.value(
        value: context.read<MyBookingBloc>(),
        child: CancelBookingDialog(bookingId: widget.bookingId),
      ),
    );
  }

  void _listenCancelStatus(MyBookingState state) {
    if (state.cancelStatus == CancelBookingStatus.failure) {
      ToastHelper.showErrorToast(
        context,
        'Lỗi khi hủy vé: ${state.errorMessage}',
      );
      return;
    }

    if (state.cancelStatus == CancelBookingStatus.success) {
      ToastHelper.showSuccessToast(context, 'Hủy vé thành công');
      Navigator.pop(context, true);
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return AppScaffold(
      appBar: AppBar(
        title: Text(
          "Chi tiết đặt vé",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      body: BlocConsumer<MyBookingBloc, MyBookingState>(
        listenWhen: (prev, curr) => prev.cancelStatus != curr.cancelStatus,
        listener: (__, state) => _listenCancelStatus(state),
        builder: (__, state) {
          if (state.detailStatus == MyBookingDetailStatus.loading) {
            return const MyBookingDetailLoading();
          }

          if (state.detailStatus == MyBookingDetailStatus.failure) {
            return Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Icon(Icons.error_outline, size: 64, color: Colors.grey[400]),
                  const SizedBox(height: 16),
                  Text(
                    'Có lỗi xảy ra',
                    style: context.textStyle16.copyWith(color: Colors.grey),
                  ),
                  const SizedBox(height: 8),
                  Text(
                    state.errorMessage,
                    style: context.textStyle14.copyWith(
                      color: Colors.grey[600],
                    ),
                    textAlign: TextAlign.center,
                  ),
                ],
              ),
            );
          }

          if (state.detailStatus != MyBookingDetailStatus.success) {
            return const SizedBox.shrink();
          }

          final booking = state.bookingDetail;

          final departureDateTime = DateFormatterHelper.parseIsoDateTime(
            booking.departureDateTime,
          );

          final isUpcoming =
              departureDateTime?.isAfter(DateTime.now()) ?? false;

          final canCancel = isUpcoming && booking.bookingStatus == BookingStatus.confirmed.value();

          return SingleChildScrollView(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 24),
            child: Column(
              children: [
                // Booking Code Card
                _buildBookingCodeCard(booking, colorScheme),
                const SizedBox(height: 16),

                // Trip Info Card
                _buildTripInfoCard(booking, colorScheme),
                const SizedBox(height: 16),

                // Passenger Info Card
                _buildPassengerInfoCard(booking, colorScheme),
                const SizedBox(height: 16),

                // Tickets Section
                _buildTicketsSection(booking, colorScheme),
                const SizedBox(height: 16),

                // Pickup & Dropoff
                _buildLocationCard(booking, colorScheme),
                const SizedBox(height: 16),

                // Payment Info
                _buildPaymentInfoCard(booking, colorScheme),
                const SizedBox(height: 24),

                // Cancel Button
                if (canCancel)
                  BlocBuilder<MyBookingBloc, MyBookingState>(
                    buildWhen: (prev, curr) {
                      return prev.cancelStatus != curr.cancelStatus;
                    },
                    builder: (__, state) {
                      final isLoading =
                          state.cancelStatus == CancelBookingStatus.loading;
                      return AppButton(
                        label: "Hủy vé",
                        onPressed: _showCancelDialog,
                        isLoading: isLoading,
                        type: AppButtonType.primary,
                        backgroundColor: colorScheme.error,
                      );
                    },
                  ),
              ],
            ),
          );
        },
      ),
    );
  }

  Widget _buildBookingCodeCard(
    MyBookingResponse booking,
    ColorScheme colorScheme,
  ) {
    final status = booking.bookingStatus;
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        gradient: LinearGradient(
          colors: [
            status == BookingStatus.cancelled.value()
                ? AppColor.gray700
                : colorScheme.primary,
            colorScheme.primary.withValues(alpha: 0.8),
          ],
        ),
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: colorScheme.primary.withValues(alpha: 0.3),
            blurRadius: 12,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Column(
        children: [
          Text(
            "Mã đặt vé",
            style: context.textStyle14.copyWith(
              color: Colors.white70,
              fontWeight: FontWeight.w500,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            booking.bookingCode,
            style: context.textStyle24.copyWith(
              color: Colors.white,
              fontWeight: FontWeight.w700,
              letterSpacing: 2,
            ),
          ),
          const SizedBox(height: 4),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
            decoration: BoxDecoration(
              color: Colors.white.withValues(alpha: 0.2),
              borderRadius: BorderRadius.circular(12),
            ),
            child: Text(
              _getStatusLabel(booking.bookingStatus),
              style: context.textStyle12.copyWith(
                color: Colors.white,
                fontWeight: FontWeight.w600,
              ),
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildTripInfoCard(
    MyBookingResponse booking,
    ColorScheme colorScheme,
  ) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.05),
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Container(
                padding: const EdgeInsets.all(8),
                decoration: BoxDecoration(
                  color: colorScheme.primary.withValues(alpha: 0.1),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Icon(
                  Icons.directions_bus_rounded,
                  color: colorScheme.primary,
                  size: 24,
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      booking.operatorName,
                      style: context.textStyle18.copyWith(
                        fontWeight: FontWeight.w700,
                        color: colorScheme.primary,
                      ),
                    ),
                    Text(
                      "${booking.fromProvince} → ${booking.toProvince}",
                      style: context.textStyle14.copyWith(
                        color: Colors.grey[600],
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
          const Divider(height: 24),
          _buildInfoRow(
            Icons.access_time,
            "Khởi hành",
            "${booking.departureTime} - ${booking.departureDate}",
            colorScheme,
          ),
          const SizedBox(height: 12),
          _buildInfoRow(
            Icons.event_seat,
            "Ghế đã chọn",
            booking.seats,
            colorScheme,
          ),
        ],
      ),
    );
  }

  Widget _buildPassengerInfoCard(
    MyBookingResponse booking,
    ColorScheme colorScheme,
  ) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.05),
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            "Thông tin hành khách",
            style: context.textStyle16.copyWith(fontWeight: FontWeight.w700),
          ),
          const Divider(height: 20),
          _buildInfoRow(
            Icons.person_outline,
            "Họ tên",
            booking.passenger.name,
            colorScheme,
          ),
          const SizedBox(height: 12),
          _buildInfoRow(
            Icons.phone_outlined,
            "Số điện thoại",
            booking.passenger.phone,
            colorScheme,
          ),
          const SizedBox(height: 12),
          _buildInfoRow(
            Icons.email_outlined,
            "Email",
            booking.passenger.email,
            colorScheme,
          ),
        ],
      ),
    );
  }

  Widget _buildTicketsSection(
    MyBookingResponse booking,
    ColorScheme colorScheme,
  ) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          "Vé điện tử",
          style: context.textStyle16.copyWith(fontWeight: FontWeight.w700),
        ),

        const SizedBox(height: 12),

        ...booking.tickets.map((ticket) {
          return Container(
            margin: const EdgeInsets.only(bottom: 12),
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(16),
              border: Border.all(
                color: colorScheme.primary.withValues(alpha: 0.2),
                width: 1.5,
              ),
              boxShadow: [
                BoxShadow(
                  color: Colors.black.withValues(alpha: 0.05),
                  blurRadius: 10,
                  offset: const Offset(0, 4),
                ),
              ],
            ),
            child: Column(
              children: [
                Row(
                  spacing: 12,
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            "Ghế ${ticket.seatNumber}",
                            style: context.textStyle18.copyWith(
                              fontWeight: FontWeight.w700,
                              color: colorScheme.primary,
                            ),
                          ),
                          const SizedBox(height: 4),
                          Text(
                            ticket.ticketCode,
                            style: context.textStyle12.copyWith(
                              color: Colors.grey[600],
                              fontFamily: 'monospace',
                            ),
                          ),
                        ],
                      ),
                    ),
                    GestureDetector(
                      onTap: () =>
                          showQrCodeDialog(context, qrData: ticket.qrCodeData),
                      child: QrImageView(
                        data: ticket.qrCodeData,
                        size: 100,
                        backgroundColor: Colors.white,
                      ),
                    ),
                  ],
                ),
                if (ticket.isUsed) ...[
                  const SizedBox(height: 12),
                  Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 12,
                      vertical: 6,
                    ),
                    decoration: BoxDecoration(
                      color: Colors.green.withValues(alpha: 0.1),
                      borderRadius: BorderRadius.circular(8),
                    ),
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Icon(
                          Icons.check_circle,
                          size: 16,
                          color: Colors.green[700],
                        ),
                        const SizedBox(width: 8),
                        Text(
                          "Đã sử dụng",
                          style: context.textStyle12.copyWith(
                            color: Colors.green[700],
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                      ],
                    ),
                  ),
                ],
              ],
            ),
          );
        }),
      ],
    );
  }

  void showQrCodeDialog(BuildContext context, {required String qrData}) {
    showGeneralDialog(
      context: context,
      barrierDismissible: true,
      barrierLabel: 'QR',
      barrierColor: Colors.black.withValues(alpha: 0.6),
      transitionDuration: const Duration(milliseconds: 200),
      pageBuilder: (_, __, ___) {
        return Center(
          child: Material(
            color: Colors.transparent,
            child: Container(
              padding: const EdgeInsets.all(24),
              decoration: BoxDecoration(
                color: Colors.white,
                borderRadius: BorderRadius.circular(24),
              ),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  QrImageView(
                    data: qrData,
                    size: 260,
                    backgroundColor: Colors.white,
                  ),
                  const SizedBox(height: 16),
                  Text(
                    "Quét mã để lên xe",
                    style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                      fontWeight: FontWeight.w600,
                    ),
                  ),
                ],
              ),
            ),
          ),
        );
      },
      transitionBuilder: (_, anim, __, child) {
        return ScaleTransition(
          scale: CurvedAnimation(parent: anim, curve: Curves.easeOutBack),
          child: child,
        );
      },
    );
  }

  Widget _buildLocationCard(
    MyBookingResponse booking,
    ColorScheme colorScheme,
  ) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.05),
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            "Điểm đón & trả",
            style: context.textStyle16.copyWith(fontWeight: FontWeight.w700),
          ),
          const Divider(height: 20),
          _buildLocationRow(
            Icons.location_on,
            "Điểm đón",
            booking.pickup.name,
            booking.pickup.address,
            Colors.green,
          ),
          const SizedBox(height: 16),
          _buildLocationRow(
            Icons.flag,
            "Điểm trả",
            booking.dropoff.name,
            booking.dropoff.address,
            Colors.red,
          ),
        ],
      ),
    );
  }

  Widget _buildPaymentInfoCard(
    MyBookingResponse booking,
    ColorScheme colorScheme,
  ) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.05),
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            "Thông tin thanh toán",
            style: context.textStyle16.copyWith(fontWeight: FontWeight.w700),
          ),
          const Divider(height: 20),
          _buildPriceRow("Giá vé gốc", booking.subtotal),
          const SizedBox(height: 8),
          _buildPriceRow("Tổng tiền thanh toán", booking.totalPrice),
          const SizedBox(height: 8),
          _buildPriceRow(
            "Giảm giá",
            -booking.discountAmount,
            color: booking.discountAmount > 0 ? Colors.green : Colors.red,
          ),
          const SizedBox(height: 8),
          const Divider(height: 16),
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Text(
                "Tổng thanh toán",
                style: context.textStyle16.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              Text(
                booking.totalPrice.formatVND,
                style: context.textStyle20.copyWith(
                  fontWeight: FontWeight.w700,
                  color: colorScheme.primary,
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
            decoration: BoxDecoration(
              color: _getPaymentStatusColor(
                booking.paymentStatus,
              ).withValues(alpha: 0.1),
              borderRadius: BorderRadius.circular(8),
            ),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Icon(
                  _getPaymentStatusIcon(booking.paymentStatus),
                  size: 16,
                  color: _getPaymentStatusColor(booking.paymentStatus),
                ),
                const SizedBox(width: 8),
                Text(
                  _getPaymentStatusLabel(booking.paymentStatus),
                  style: context.textStyle12.copyWith(
                    color: _getPaymentStatusColor(booking.paymentStatus),
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildInfoRow(
    IconData icon,
    String label,
    String value,
    ColorScheme colorScheme,
  ) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Icon(icon, size: 20, color: colorScheme.primary),
        const SizedBox(width: 12),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                label,
                style: context.textStyle12.copyWith(
                  color: Colors.grey[600],
                  fontWeight: FontWeight.w500,
                ),
              ),
              const SizedBox(height: 2),
              Text(
                value,
                style: context.textStyle14.copyWith(
                  fontWeight: FontWeight.w600,
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }

  Widget _buildLocationRow(
    IconData icon,
    String label,
    String name,
    String address,
    Color color,
  ) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Container(
          padding: const EdgeInsets.all(8),
          decoration: BoxDecoration(
            color: color.withValues(alpha: 0.1),
            borderRadius: BorderRadius.circular(8),
          ),
          child: Icon(icon, size: 20, color: color),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                label,
                style: context.textStyle12.copyWith(
                  color: Colors.grey[600],
                  fontWeight: FontWeight.w500,
                ),
              ),
              const SizedBox(height: 4),
              Text(
                name,
                style: context.textStyle14.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 2),
              Text(
                address,
                style: context.textStyle12.copyWith(color: Colors.grey[700]),
              ),
            ],
          ),
        ),
      ],
    );
  }

  Widget _buildPriceRow(String label, double amount, {Color? color}) {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Text(
          label,
          style: context.textStyle14.copyWith(color: Colors.grey[700]),
        ),
        Text(
          amount.formatVND,
          style: context.textStyle14.copyWith(
            fontWeight: FontWeight.w600,
            color: color,
          ),
        ),
      ],
    );
  }

  String _getStatusLabel(String status) {
    switch (status) {
      case 'CONFIRMED':
        return 'Đã xác nhận';
      case 'PENDING':
        return 'Chờ xử lý';
      case 'CANCELLED':
        return 'Đã hủy';
      default:
        return status;
    }
  }

  String _getPaymentStatusLabel(String status) {
    switch (status) {
      case 'PAID':
        return 'Đã thanh toán';
      case 'PENDING':
        return 'Chờ thanh toán';
      case 'FAILED':
        return 'Thanh toán thất bại';
      default:
        return status;
    }
  }

  Color _getPaymentStatusColor(String status) {
    switch (status) {
      case 'PAID':
        return Colors.green;
      case 'PENDING':
        return Colors.orange;
      case 'FAILED':
        return Colors.red;
      default:
        return Colors.grey;
    }
  }

  IconData _getPaymentStatusIcon(String status) {
    switch (status) {
      case 'PAID':
        return Icons.check_circle;
      case 'PENDING':
        return Icons.pending;
      case 'FAILED':
        return Icons.error;
      default:
        return Icons.info;
    }
  }
}
