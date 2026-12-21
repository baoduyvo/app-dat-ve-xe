import 'package:flutter/material.dart';
import 'package:shimmer/shimmer.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class TripSeatLoading extends StatelessWidget {
  const TripSeatLoading({super.key});

  Widget _shimmerBox({double? width, double height = 16, double radius = 8}) {
    return Shimmer.fromColors(
      baseColor: AppColor.gray200,
      highlightColor: AppColor.gray400,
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

  Widget _seatShimmer(BuildContext context) {
    return GridView.builder(
      padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 12),
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 4,
        crossAxisSpacing: 16,
        mainAxisSpacing: 16,
      ),
      itemCount: 20,
      itemBuilder: (_, __) {
        return _shimmerBox(height: 48, radius: 10);
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    return _seatShimmer(context);
  }
}
