import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_badge.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';

class AdminBookingDetailScreen extends StatelessWidget {
  final Map<String, dynamic> booking;

  const AdminBookingDetailScreen({
    super.key,
    required this.booking,
  });

  Color _statusColor(String status) {
    switch (status) {
      case "Completed":
        return Colors.green;
      case "Pending":
        return Colors.orange;
      case "Cancelled":
        return Colors.red;
      case "Refunded":
        return Colors.blueGrey;
      default:
        return Colors.grey;
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          "Chi tiết vé ${booking["id"]}",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            children: [
              // --- Header Card ----
              AppCard(
                padding: const EdgeInsets.all(20),
                margin: const EdgeInsets.only(bottom: 20),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          booking["id"],
                          style: context.textStyle18.copyWith(
                            fontWeight: FontWeight.w700,
                            color: colorScheme.onSurface,
                          ),
                        ),
                        const SizedBox(height: 6),
                        Text(
                          booking["route"],
                          style: context.textStyle14.copyWith(
                            color: colorScheme.onSurface.withValues(alpha: 0.6),
                          ),
                        ),
                      ],
                    ),
                    AppBadge(
                      label: booking["status"],
                      color: _statusColor(booking["status"]),
                    ),
                  ],
                ),
              ),

              // --- Customer Info ----
              AppCard(
                padding: const EdgeInsets.all(20),
                margin: const EdgeInsets.only(bottom: 20),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      "Thông tin khách hàng",
                      style: context.textStyle16.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 16),
                    _infoRow(context, "Họ tên", booking["customer"]),
                    _infoRow(context, "Email", booking["email"] ?? "—"),
                    _infoRow(context, "Số điện thoại", booking["phone"] ?? "—"),
                  ],
                ),
              ),

              // --- Trip Info ----
              AppCard(
                padding: const EdgeInsets.all(20),
                margin: const EdgeInsets.only(bottom: 20),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      "Thông tin chuyến xe",
                      style: context.textStyle16.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 16),
                    _infoRow(context, "Tuyến", booking["route"]),
                    _infoRow(
                      context,
                      "Thời gian",
                      DateFormat("HH:mm dd/MM/yyyy").format(
                        DateTime.parse(booking["departure"]),
                      ),
                    ),
                    _infoRow(context, "Xe chạy", booking["bus"] ?? "Chưa cập nhật"),
                    _infoRow(context, "Ghế đã đặt", booking["seat"] ?? "—"),
                  ],
                ),
              ),

              // --- Payment Info ----
              AppCard(
                padding: const EdgeInsets.all(20),
                margin: const EdgeInsets.only(bottom: 20),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      "Thông tin thanh toán",
                      style: context.textStyle16.copyWith(
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                    const SizedBox(height: 16),
                    _infoRow(
                      context,
                      "Giá vé",
                      "${NumberFormat('#,###').format(booking["price"])}đ",
                    ),
                    _infoRow(context, "Phương thức", booking["method"] ?? "Chưa cập nhật"),
                    _infoRow(context, "Mã giao dịch", booking["transactionId"] ?? "—"),
                  ],
                ),
              ),

              // --- Admin Action Buttons ---
              const SizedBox(height: 8),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  // In vé
                  Expanded(
                    child: AppButton(
                      label: "In vé",
                      type: AppButtonType.outline,
                      onPressed: () {},
                    ),
                  ),
                  const SizedBox(width: 12),

                  // Xem chuyến
                  Expanded(
                    child: AppButton(
                      label: "Xem chuyến",
                      type: AppButtonType.outline,
                      onPressed: () {},
                    ),
                  ),
                ],
              ),

              const SizedBox(height: 14),

              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  // Hoàn tiền
                  if (booking["status"] == "Completed")
                    Expanded(
                      child: AppButton(
                        label: "Hoàn tiền",
                        type: AppButtonType.text,
                        onPressed: () {
                          showDialog(
                            context: context,
                            builder: (_) => AppDialog(
                              title: "Hoàn tiền vé",
                              description:
                                  "Bạn có chắc muốn hoàn tiền cho vé ${booking["id"]}?",
                              type: AppDialogType.warning,
                              confirmText: "Hoàn tiền",
                              cancelText: "Hủy",
                              onConfirm: () => Navigator.pop(context),
                            ),
                          );
                        },
                      ),
                    ),

                  if (booking["status"] == "Completed")
                    const SizedBox(width: 12),

                  // Hủy vé
                  if (booking["status"] == "Pending")
                    Expanded(
                      child: AppButton(
                        label: "Hủy vé",
                        type: AppButtonType.text,
                        onPressed: () {
                          showDialog(
                            context: context,
                            builder: (_) => AppDialog(
                              title: "Hủy vé",
                              description:
                                  "Bạn có chắc muốn hủy vé ${booking["id"]}?",
                              type: AppDialogType.warning,
                              confirmText: "Hủy vé",
                              cancelText: "Đóng",
                              onConfirm: () => Navigator.pop(context),
                            ),
                          );
                        },
                      ),
                    ),
                ],
              ),

              const SizedBox(height: 40),
            ],
          ),
        ),
      ),
    );
  }

  // --- Shared Row Display ---
  Widget _infoRow(BuildContext context, String label, String value) {
    final colorScheme = Theme.of(context).colorScheme;

    return Padding(
      padding: const EdgeInsets.only(bottom: 10),
      child: Row(
        children: [
          SizedBox(
            width: 130,
            child: Text(
              label,
              style: context.textStyle14.copyWith(
                fontWeight: FontWeight.w600,
                color: colorScheme.onSurface,
              ),
            ),
          ),
          Expanded(
            child: Text(
              value,
              style: context.textStyle14.copyWith(
                color: colorScheme.onSurface.withValues(alpha: 0.7),
              ),
            ),
          ),
        ],
      ),
    );
  }
}
