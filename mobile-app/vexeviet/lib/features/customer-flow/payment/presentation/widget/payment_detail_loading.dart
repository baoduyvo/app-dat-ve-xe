import 'package:flutter/material.dart';
import 'package:shimmer/shimmer.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class PaymentDetailLoading extends StatelessWidget {
  const PaymentDetailLoading({super.key});

  Widget _shimmerBox(double width, double height, {double radius = 8}) {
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

  Widget _buildCard(List<Widget> children) {
    return Container(
      padding: const EdgeInsets.all(16),
      margin: const EdgeInsets.only(bottom: 16),
      decoration: BoxDecoration(
        color: AppColor.white,
        borderRadius: BorderRadius.circular(16),
        boxShadow: [
          BoxShadow(
            color: AppColor.shadowColor,
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Column(crossAxisAlignment: CrossAxisAlignment.start, children: children),
    );
  }

  @override
  Widget build(BuildContext context) {
    return SafeArea(
      child: Column(
        children: [
          Expanded(
            child: SingleChildScrollView(
              padding: const EdgeInsets.all(20),
              child: Column(
                children: [
                  // Status card
                  _buildCard([
                    Center(child: _shimmerBox(80, 80, radius: 40)),
                    const SizedBox(height: 16),
                    Center(child: _shimmerBox(180, 20)),
                    const SizedBox(height: 8),
                    Center(child: _shimmerBox(140, 14)),
                  ]),

                  const SizedBox(height: 24),

                  // Booking info
                  _buildCard([
                    _shimmerBox(140, 18),
                    const SizedBox(height: 16),
                    _shimmerBox(double.infinity, 14),
                    const SizedBox(height: 12),
                    _shimmerBox(double.infinity, 14),
                    const SizedBox(height: 12),
                    _shimmerBox(double.infinity, 14),
                  ]),

                  // Payment info
                  _buildCard([
                    _shimmerBox(160, 18),
                    const SizedBox(height: 16),
                    _shimmerBox(double.infinity, 14),
                    const SizedBox(height: 12),
                    _shimmerBox(120, 20),
                  ]),

                  // Passenger info
                  _buildCard([
                    _shimmerBox(170, 18),
                    const SizedBox(height: 16),
                    _shimmerBox(double.infinity, 14),
                    const SizedBox(height: 12),
                    _shimmerBox(double.infinity, 14),
                  ]),
                ],
              ),
            ),
          ),

          // Footer buttons
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 16),
            decoration: BoxDecoration(
              color: Colors.white,
              boxShadow: [
                BoxShadow(
                  color: Colors.black.withValues(alpha: 0.08),
                  blurRadius: 12,
                  offset: const Offset(0, -4),
                ),
              ],
            ),
            child: Column(
              children: [
                _shimmerBox(double.infinity, 44, radius: 12),
                const SizedBox(height: 12),
                _shimmerBox(double.infinity, 44, radius: 12),
              ],
            ),
          ),
        ],
      ),
    );
  }
}
