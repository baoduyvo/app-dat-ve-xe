import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/extensions/format_number_money_ext.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/cancel_booking_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/bloc/my_booking_bloc.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/widget/status/cancellation_fee_loading.dart';

class CancelBookingDialog extends StatefulWidget {
  final int bookingId;

  const CancelBookingDialog({super.key, required this.bookingId});

  @override
  State<CancelBookingDialog> createState() => CancelBookingDialogState();
}

class CancelBookingDialogState extends State<CancelBookingDialog> {
  final _reasonController = TextEditingController();
  final _descriptionController = TextEditingController();

  @override
  void initState() {
    super.initState();
    context.read<MyBookingBloc>().add(
      CalculateCancellationFeeEvent(widget.bookingId),
    );
  }

  @override
  void dispose() {
    _reasonController.dispose();
    _descriptionController.dispose();
    super.dispose();
  }

  void _onConfirmCancel() {
    final request = CancelBookingRequest(
      reason: _reasonController.text.isEmpty ? null : _reasonController.text,
      description: _descriptionController.text.isEmpty
          ? null
          : _descriptionController.text,
    );

    context.read<MyBookingBloc>().add(
      CancelMyBookingEvent(widget.bookingId, request),
    );

    Navigator.pop(context);
  }

  @override
  Widget build(BuildContext context) {
    return Dialog(
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(20)),
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Icon(
              Icons.warning_amber_rounded,
              size: 64,
              color: Colors.orange[700],
            ),
            const SizedBox(height: 16),
            Text(
              "Xác nhận hủy vé",
              style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
            ),
            const SizedBox(height: 8),
            Text(
              "Bạn có chắc chắn muốn hủy vé này không?",
              style: context.textStyle14.copyWith(color: Colors.grey[700]),
              textAlign: TextAlign.center,
            ),
            const SizedBox(height: 16),

            // Cancellation Fee Info
            BlocBuilder<MyBookingBloc, MyBookingState>(
              builder: (__, state) {
                if (state.feeStatus == CancellationFeeStatus.loading) {
                  return const CancellationFeeLoading();
                }

                if (state.feeStatus == CancellationFeeStatus.success) {
                  final fee = state.feeResponse;
                  return Container(
                    padding: const EdgeInsets.all(12),
                    decoration: BoxDecoration(
                      color: Colors.orange.withValues(alpha: 0.1),
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: Column(
                      children: [
                        _buildFeeRow("Tổng tiền", fee.totalAmount.formatVND),
                        const SizedBox(height: 4),
                        _buildFeeRow(
                          "Phí hủy",
                          "(${(fee.cancellationFee / fee.totalAmount * 100).toStringAsFixed(0)}%) ${fee.cancellationFee.formatVND}",
                          color: Colors.red,
                        ),
                        const Divider(height: 12),
                        _buildFeeRow(
                          "Số tiền hoàn lại",
                          fee.refundAmount.formatVND,
                          isBold: true,
                          color: Colors.green,
                        ),
                      ],
                    ),
                  );
                }

                return const SizedBox.shrink();
              },
            ),

            const SizedBox(height: 16),

            // Reason Input
            TextField(
              controller: _reasonController,
              decoration: InputDecoration(
                labelText: "Lý do hủy (tùy chọn)",
                hintText: "Nhập lý do hủy vé",
                border: OutlineInputBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
                contentPadding: const EdgeInsets.symmetric(
                  horizontal: 16,
                  vertical: 12,
                ),
              ),
              maxLines: 2,
            ),
            const SizedBox(height: 24),

            // Buttons
            Row(
              children: [
                Expanded(
                  child: AppButton(
                    label: "Đóng",
                    type: AppButtonType.outline,
                    onPressed: () => Navigator.pop(context),
                  ),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: BlocBuilder<MyBookingBloc, MyBookingState>(
                    buildWhen: (prev, curr) {
                      return prev.cancelStatus != curr.cancelStatus;
                    },
                    builder: (__, state) {
                      final isLoading =
                          state.cancelStatus == CancelBookingStatus.loading;
                      return AppButton(
                        label: "Xác nhận",
                        isLoading: isLoading,
                        onPressed: _onConfirmCancel,
                      );
                    },
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Widget _buildFeeRow(
    String label,
    String value, {
    bool isBold = false,
    Color? color,
  }) {
    return Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Text(
          label,
          style: context.textStyle14.copyWith(
            fontWeight: isBold ? FontWeight.w700 : FontWeight.w500,
            color: color,
          ),
        ),
        Text(
          value,
          style: context.textStyle14.copyWith(
            fontWeight: isBold ? FontWeight.w700 : FontWeight.w600,
            color: color,
          ),
        ),
      ],
    );
  }
}
