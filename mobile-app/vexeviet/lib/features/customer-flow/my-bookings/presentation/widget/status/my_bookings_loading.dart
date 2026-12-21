import 'package:flutter/material.dart';
import 'package:shimmer/shimmer.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class MyBookingsLoading extends StatelessWidget {
  final int itemCount;

  const MyBookingsLoading({super.key, this.itemCount = 5});

  @override
  Widget build(BuildContext context) {
    return ListView.builder(
      padding: const EdgeInsets.all(16),
      itemCount: itemCount,
      itemBuilder: (_, __) => const _BookingCardLoading(),
    );
  }
}

class _BookingCardLoading extends StatelessWidget {
  const _BookingCardLoading();

  Widget _shimmerBox(double width, double height, {double radius = 6}) {
    return Shimmer.fromColors(
      baseColor: AppColor.gray100,
      highlightColor: AppColor.gray200,
      child: Container(
        width: width,
        height: height,
        decoration: BoxDecoration(
          color: AppColor.gray200,
          borderRadius: BorderRadius.circular(radius),
        ),
      ),
    );
  }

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
          // Header: Bus name + QR placeholder
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              _shimmerBox(150, 18),
              _shimmerBox(60, 60, radius: 8), // QR code placeholder
            ],
          ),
          const SizedBox(height: 12),

          // Route info
          _shimmerBox(200, 16),
          const SizedBox(height: 8),
          _shimmerBox(180, 14),
          const SizedBox(height: 8),
          _shimmerBox(120, 14),

          const SizedBox(height: 16),

          // Footer: Price + Button
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              _shimmerBox(100, 16),
              _shimmerBox(90, 36, radius: 8),
            ],
          ),
        ],
      ),
    );
  }
}