import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:qr_flutter/qr_flutter.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/format_number_money_ext.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/booking_status.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/my_booking_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/bloc/my_booking_bloc.dart';

class MyBookingCard extends StatelessWidget {
  final MyBookingResponse booking;
  final BookingStatus status;

  const MyBookingCard({super.key, required this.booking, required this.status});

  @override
  Widget build(BuildContext context) {
    return Container(
      margin: const EdgeInsets.only(bottom: 16),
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
          _Header(booking: booking),
          const SizedBox(height: 8),
          _TripInfo(booking: booking),
          const Divider(height: 20),
          _Footer(booking: booking, status: status),
        ],
      ),
    );
  }
}

class _Header extends StatelessWidget {
  final MyBookingResponse booking;
  const _Header({required this.booking});

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Expanded(
          child: Text(
            booking.operatorName,
            style: context.textStyle18.copyWith(
              fontWeight: FontWeight.w700,
              color: colorScheme.primary,
            ),
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
          ),
        ),
        if (booking.tickets.isNotEmpty)
          QrImageView(
            data: booking.tickets.first.qrCodeData,
            size: 60,
            backgroundColor: Colors.white,
          ),
      ],
    );
  }
}

class _TripInfo extends StatelessWidget {
  final MyBookingResponse booking;
  const _TripInfo({required this.booking});

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          "${booking.fromProvince} → ${booking.toProvince}",
          style: context.textStyle16.copyWith(fontWeight: FontWeight.w600),
        ),
        const SizedBox(height: 4),
        Text(
          "${booking.departureTime} - ${booking.departureDate}",
          style: context.textStyle14.copyWith(color: Colors.grey[700]),
        ),
        const SizedBox(height: 4),
        Text(
          "Ghế: ${booking.seats}",
          style: context.textStyle14.copyWith(color: Colors.grey[700]),
        ),
      ],
    );
  }
}

class _Footer extends StatelessWidget {
  final MyBookingResponse booking;
  final BookingStatus status;

  const _Footer({required this.booking, required this.status});

  Future<void> _navigateToBookingDetail(BuildContext context) async {
    final result = await Navigator.pushNamed(
      context,
      AppRouter.myBookingDetail,
      arguments: booking.bookingId,
    );

    if (result != null && result is bool) {
      if (!context.mounted) return;
      context.read<MyBookingBloc>().add(MyBookingChangeTabEvent(2));
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Text(
          booking.totalPrice.formatVND,
          style: context.textStyle16.copyWith(
            fontWeight: FontWeight.w700,
            color: colorScheme.primary,
          ),
        ),
        if (status == BookingStatus.confirmed)
          AppButton(
            label: "Xem vé",
            type: AppButtonType.outline,
            width: MediaQuery.of(context).size.width * 0.3,
            onPressed: () => _navigateToBookingDetail(context),
          )
        else if (status == BookingStatus.cancelled)
          Text("Đã hủy", style: context.textStyle14.copyWith(color: Colors.red))
        else
          Text(
            "Hoàn thành",
            style: context.textStyle14.copyWith(color: Colors.green),
          ),
      ],
    );
  }
}
