import 'package:flutter/material.dart';
import 'package:shimmer/shimmer.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class PopularTripListLoading extends StatelessWidget {
  final int itemCount;

  const PopularTripListLoading({
    super.key,
    this.itemCount = 5,
  });

  @override
  Widget build(BuildContext context) {
    return ListView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      itemCount: itemCount,
      itemBuilder: (_, __) => const _PopularTripItemLoading(),
    );
  }
}

class _PopularTripItemLoading extends StatelessWidget {
  const _PopularTripItemLoading();

  Widget _shimmerBox(
    double width,
    double height, {
    double radius = 6,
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
    return Container(
      margin: const EdgeInsets.only(bottom: 16),
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(14),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.05),
            blurRadius: 8,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Row(
        children: [
          // Logo shimmer
          _shimmerBox(48, 48, radius: 8),

          const SizedBox(width: 12),

          // Route info shimmer
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                _shimmerBox(160, 16), // routeDisplay
                const SizedBox(height: 6),
                _shimmerBox(120, 14), // priceRange
                const SizedBox(height: 6),

                // booking count shimmer
                Row(
                  children: [
                    Icon(
                      Icons.people_outline,
                      size: 14,
                      color: Colors.grey.withValues(alpha: 0.3),
                    ),
                    const SizedBox(width: 4),
                    _shimmerBox(80, 12),
                  ],
                ),
              ],
            ),
          ),

          const SizedBox(width: 8),

          // Chevron (icon thật cho đỡ trống)
          const Icon(
            Icons.chevron_right_rounded,
            color: Colors.grey,
          ),
        ],
      ),
    );
  }
}
