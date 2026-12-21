import 'package:flutter/material.dart';
import 'package:shimmer/shimmer.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class CancellationFeeLoading extends StatelessWidget {
  const CancellationFeeLoading({super.key});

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
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: Colors.orange.withValues(alpha: 0.1),
        borderRadius: BorderRadius.circular(12),
      ),
      child: Column(
        children: [
          // Total row
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              _shimmerBox(80, 14),
              _shimmerBox(120, 14),
            ],
          ),
          const SizedBox(height: 8),
          
          // Fee row
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              _shimmerBox(60, 14),
              _shimmerBox(100, 14),
            ],
          ),
          const SizedBox(height: 8),
          
          Divider(height: 12, color: AppColor.gray300),
          const SizedBox(height: 4),
          
          // Refund row
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              Expanded(child: _shimmerBox(120, 14)),
              Expanded(child: _shimmerBox(140, 16)),
            ],
          ),
        ],
      ),
    );
  }
}