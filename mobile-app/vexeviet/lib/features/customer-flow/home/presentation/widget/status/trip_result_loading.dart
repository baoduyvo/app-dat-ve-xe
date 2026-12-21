import 'package:flutter/material.dart';
import 'package:shimmer/shimmer.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class TripResultLoading extends StatelessWidget {
  final int itemCount;

  const TripResultLoading({super.key, this.itemCount = 10});

  @override
  Widget build(BuildContext context) {
    return ListView.builder(
      padding: const EdgeInsets.all(16),
      itemCount: itemCount,
      itemBuilder: (_, __) => const _TripCardItemLoading(),
    );
  }
}

class _TripCardItemLoading extends StatelessWidget {
  const _TripCardItemLoading();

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
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      margin: const EdgeInsets.only(bottom: 16),
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: AppColor.white,
        borderRadius: BorderRadius.circular(14),
        boxShadow: [
          BoxShadow(
            color: AppColor.shadowColor,
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Header shimmer: operator + vehicle type
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [_shimmerBox(120, 18), _shimmerBox(60, 16)],
          ),
          const SizedBox(height: 8),

          // Route info shimmer
          Row(
            children: [
              Icon(
                Icons.directions_bus_rounded,
                color: colorScheme.primary.withValues(alpha: 0.3),
                size: 28,
              ),
              const SizedBox(width: 8),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _shimmerBox(180, 14),
                    const SizedBox(height: 6),
                    _shimmerBox(120, 12),
                  ],
                ),
              ),
              const SizedBox(width: 8),
              _shimmerBox(70, 18), // price shimmer
            ],
          ),
          const SizedBox(height: 12),

          // Button shimmer
          _shimmerBox(double.infinity, 40, radius: 10),
        ],
      ),
    );
  }
}
