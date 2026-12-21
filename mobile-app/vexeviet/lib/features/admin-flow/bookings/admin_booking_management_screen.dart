import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_badge.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_text_field.dart';

class AdminBookingManagementScreen extends StatefulWidget {
  const AdminBookingManagementScreen({super.key});

  @override
  State<AdminBookingManagementScreen> createState() =>
      _AdminBookingManagementScreenState();
}

class _AdminBookingManagementScreenState
    extends State<AdminBookingManagementScreen> {
  final TextEditingController _searchCtrl = TextEditingController();

  final List<Map<String, dynamic>> _bookings = [
    {
      "id": "BK0001",
      "customer": "Nguyễn Văn A",
      "route": "TP. HCM → Đà Lạt",
      "departure": "2025-11-15 07:30",
      "price": 280000,
      "status": "Completed",
    },
    {
      "id": "BK0002",
      "customer": "Trần Thị B",
      "route": "TP. HCM → Nha Trang",
      "departure": "2025-11-15 09:00",
      "price": 320000,
      "status": "Pending",
    },
    {
      "id": "BK0003",
      "customer": "Nguyễn Hữu C",
      "route": "Đà Lạt → TP. HCM",
      "departure": "2025-11-15 22:00",
      "price": 300000,
      "status": "Cancelled",
    },
  ];

  List<Map<String, dynamic>> get _filteredBookings {
    final query = _searchCtrl.text.toLowerCase();

    return _bookings
        .where(
          (b) =>
              b["id"].toLowerCase().contains(query) ||
              b["customer"].toLowerCase().contains(query) ||
              b["route"].toLowerCase().contains(query),
        )
        .toList();
  }

  // Cancel booking
  void _onCancelBooking(String id) {
    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Hủy vé",
        description: "Bạn chắc chắn muốn hủy vé $id?",
        type: AppDialogType.warning,
        confirmText: "Hủy vé",
        cancelText: "Đóng",
        onConfirm: () {
          setState(() {
            final item = _bookings.firstWhere((e) => e["id"] == id);
            item["status"] = "Cancelled";
          });
          Navigator.pop(context);
        },
      ),
    );
  }

  // Refund booking
  void _onRefundBooking(String id) {
    showDialog(
      context: context,
      builder: (_) => AppDialog(
        title: "Hoàn tiền vé",
        description: "Xác nhận hoàn tiền cho vé $id?",
        type: AppDialogType.info,
        confirmText: "Hoàn tiền",
        cancelText: "Đóng",
        onConfirm: () {
          setState(() {
            final item = _bookings.firstWhere((e) => e["id"] == id);
            item["status"] = "Refunded";
          });
          Navigator.pop(context);
        },
      ),
    );
  }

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

  void _onBookingDetail(Map<String, dynamic> booking) {
    Navigator.pushNamed(
      context,
      AppRouter.adminBookingDetail,
      arguments: booking,
    );
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
        title: Text(
          "Quản lý vé",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
      ),
      body: SafeArea(
        child: Column(
          children: [
            // --- Search Field ---
            Padding(
              padding: const EdgeInsets.all(16),
              child: AppTextField(
                label: "Tìm kiếm vé...",
                controller: _searchCtrl,
                hintText: "Tìm theo mã, tên khách, tuyến...",
                onChanged: (_) => setState(() {}),
              ),
            ),

            // --- Booking List ---
            Expanded(
              child: _filteredBookings.isEmpty
                  ? Center(
                      child: Text(
                        "Không tìm thấy vé nào.",
                        style: context.textStyle16.copyWith(
                          color: colorScheme.onSurface.withValues(alpha: 0.6),
                        ),
                      ),
                    )
                  : ListView.builder(
                      padding: const EdgeInsets.symmetric(horizontal: 16),
                      itemCount: _filteredBookings.length,
                      itemBuilder: (_, index) {
                        final booking = _filteredBookings[index];

                        return AppCard(
                          padding: const EdgeInsets.all(16),
                          margin: const EdgeInsets.only(bottom: 16),
                          child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              // ID + STATUS
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  Text(
                                    booking["id"],
                                    style: context.textStyle16.copyWith(
                                      fontWeight: FontWeight.w700,
                                      color: colorScheme.onSurface,
                                    ),
                                  ),
                                  AppBadge(
                                    label: booking["status"],
                                    color: _statusColor(booking["status"]),
                                  ),
                                ],
                              ),
                              const SizedBox(height: 10),

                              // INFO BLOCK
                              _infoItem(
                                context,
                                "Khách hàng",
                                booking["customer"],
                              ),
                              _infoItem(context, "Tuyến", booking["route"]),
                              _infoItem(
                                context,
                                "Thời gian",
                                DateFormat(
                                  "HH:mm dd/MM/yyyy",
                                ).format(DateTime.parse(booking["departure"])),
                              ),
                              _infoItem(
                                context,
                                "Giá vé",
                                "${NumberFormat('#,###').format(booking["price"])}đ",
                              ),

                              Divider(
                                height: 24,
                                color: colorScheme.outline.withValues(
                                  alpha: 0.15,
                                ),
                              ),

                              // ACTIONS
                              Row(
                                mainAxisAlignment:
                                    MainAxisAlignment.spaceBetween,
                                children: [
                                  AppButton(
                                    label: "Chi tiết",
                                    type: AppButtonType.outline,
                                    onPressed: () => _onBookingDetail(booking),
                                  ),
                                  Row(
                                    children: [
                                      if (booking["status"] == "Completed")
                                        AppButton(
                                          label: "Hoàn tiền",
                                          type: AppButtonType.text,
                                          onPressed: () =>
                                              _onRefundBooking(booking["id"]),
                                        ),
                                      if (booking["status"] == "Pending")
                                        AppButton(
                                          label: "Hủy vé",
                                          type: AppButtonType.text,
                                          onPressed: () =>
                                              _onCancelBooking(booking["id"]),
                                        ),
                                    ],
                                  ),
                                ],
                              ),
                            ],
                          ),
                        );
                      },
                    ),
            ),
          ],
        ),
      ),
    );
  }

  // --- INFO ROW ---
  Widget _infoItem(BuildContext context, String label, String value) {
    final colorScheme = Theme.of(context).colorScheme;

    return Padding(
      padding: const EdgeInsets.only(bottom: 6),
      child: Row(
        children: [
          Text(
            "$label: ",
            style: context.textStyle14.copyWith(
              fontWeight: FontWeight.w600,
              color: colorScheme.onSurface,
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
