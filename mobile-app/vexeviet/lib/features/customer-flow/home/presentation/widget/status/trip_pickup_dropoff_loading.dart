import 'package:flutter/material.dart';
import 'package:shimmer/shimmer.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class TripPickupDropoffLoading extends StatelessWidget {
  final int itemCount;

  const TripPickupDropoffLoading({
    super.key,
    this.itemCount = 5,
  });

  Widget _shimmerBox({
    double? width,
    double height = 16,
    double radius = 8,
  }) {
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
    return Column(
      children: List.generate(
        itemCount,
        (index) => Padding(
          padding: const EdgeInsets.only(bottom: 8),
          child: Container(
            padding: const EdgeInsets.all(16),
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(12),
              border: Border.all(
                color: Colors.grey.withValues(alpha: 0.2),
              ),
            ),
            child: Row(
              children: [
                // Radio button shimmer
                _shimmerBox(
                  width: 24,
                  height: 24,
                  radius: 12,
                ),
                const SizedBox(width: 12),
                // Text shimmer với độ dài ngẫu nhiên
                Expanded(
                  child: _shimmerBox(
                    width: index.isEven ? double.infinity : 200,
                    height: 16,
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}