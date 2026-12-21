import 'package:flutter/material.dart';
import 'package:shimmer/shimmer.dart';
import 'package:vexeviet/common/constants/app_color.dart';

class MyBookingDetailLoading extends StatelessWidget {
  const MyBookingDetailLoading({super.key});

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

  Widget _buildSection(Widget child) {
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
      child: child,
    );
  }

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      padding: const EdgeInsets.all(16),
      child: Column(
        children: [
          // Booking Code Card
          _buildBookingCodeCard(),
          const SizedBox(height: 16),

          // Trip Info Card
          _buildTripInfoCard(),
          const SizedBox(height: 16),

          // Passenger Info Card
          _buildPassengerInfoCard(),
          const SizedBox(height: 16),

          // Tickets Section
          _buildTicketsSection(),
          const SizedBox(height: 16),

          // Location Card
          _buildLocationCard(),
          const SizedBox(height: 16),

          // Payment Info Card
          _buildPaymentInfoCard(),
          const SizedBox(height: 24),

          // Cancel Button Placeholder
          _shimmerBox(double.infinity, 48, radius: 12),
        ],
      ),
    );
  }

  Widget _buildBookingCodeCard() {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        gradient: LinearGradient(
          colors: [
            AppColor.gray300,
            AppColor.gray200,
          ],
        ),
        borderRadius: BorderRadius.circular(16),
      ),
      child: Column(
        children: [
          _shimmerBox(80, 12),
          const SizedBox(height: 8),
          _shimmerBox(180, 24),
          const SizedBox(height: 8),
          _shimmerBox(100, 20, radius: 12),
        ],
      ),
    );
  }

  Widget _buildTripInfoCard() {
    return _buildSection(
      Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              _shimmerBox(40, 40, radius: 8),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _shimmerBox(150, 16),
                    const SizedBox(height: 4),
                    _shimmerBox(200, 14),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          Divider(color: AppColor.gray200),
          const SizedBox(height: 16),
          
          // Departure time row
          Row(
            children: [
              _shimmerBox(20, 20),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _shimmerBox(80, 12),
                    const SizedBox(height: 4),
                    _shimmerBox(180, 14),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          
          // Seats row
          Row(
            children: [
              _shimmerBox(20, 20),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _shimmerBox(60, 12),
                    const SizedBox(height: 4),
                    _shimmerBox(120, 14),
                  ],
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildPassengerInfoCard() {
    return _buildSection(
      Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _shimmerBox(150, 16),
          const SizedBox(height: 16),
          Divider(color: AppColor.gray200),
          const SizedBox(height: 16),
          
          // Name row
          Row(
            children: [
              _shimmerBox(20, 20),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _shimmerBox(60, 12),
                    const SizedBox(height: 4),
                    _shimmerBox(140, 14),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          
          // Phone row
          Row(
            children: [
              _shimmerBox(20, 20),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _shimmerBox(100, 12),
                    const SizedBox(height: 4),
                    _shimmerBox(110, 14),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 16),
          
          // Email row
          Row(
            children: [
              _shimmerBox(20, 20),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _shimmerBox(50, 12),
                    const SizedBox(height: 4),
                    _shimmerBox(180, 14),
                  ],
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildTicketsSection() {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        _shimmerBox(80, 16),
        const SizedBox(height: 12),
        
        // Ticket 1
        _buildTicketCard(),
        const SizedBox(height: 12),
        
        // Ticket 2 (optional)
        _buildTicketCard(),
      ],
    );
  }

  Widget _buildTicketCard() {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(
          color: AppColor.gray200,
          width: 1.5,
        ),
        boxShadow: [
          BoxShadow(
            color: Colors.black.withValues(alpha: 0.05),
            blurRadius: 10,
            offset: const Offset(0, 4),
          ),
        ],
      ),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _shimmerBox(80, 18),
              const SizedBox(height: 4),
              _shimmerBox(200, 12),
            ],
          ),
          _shimmerBox(100, 100, radius: 8), // QR code placeholder
        ],
      ),
    );
  }

  Widget _buildLocationCard() {
    return _buildSection(
      Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _shimmerBox(120, 16),
          const SizedBox(height: 16),
          Divider(color: AppColor.gray200),
          const SizedBox(height: 16),
          
          // Pickup location
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _shimmerBox(40, 40, radius: 8),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _shimmerBox(70, 12),
                    const SizedBox(height: 4),
                    _shimmerBox(150, 14),
                    const SizedBox(height: 4),
                    _shimmerBox(double.infinity, 12),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 20),
          
          // Dropoff location
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _shimmerBox(40, 40, radius: 8),
              const SizedBox(width: 12),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    _shimmerBox(70, 12),
                    const SizedBox(height: 4),
                    _shimmerBox(150, 14),
                    const SizedBox(height: 4),
                    _shimmerBox(double.infinity, 12),
                  ],
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildPaymentInfoCard() {
    return _buildSection(
      Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _shimmerBox(150, 16),
          const SizedBox(height: 16),
          Divider(color: AppColor.gray200),
          const SizedBox(height: 16),
          
          // Subtotal row
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              _shimmerBox(100, 14),
              _shimmerBox(120, 14),
            ],
          ),
          const SizedBox(height: 12),
          
          // Discount row
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              _shimmerBox(80, 14),
              _shimmerBox(100, 14),
            ],
          ),
          const SizedBox(height: 12),
          
          Divider(color: AppColor.gray200),
          const SizedBox(height: 12),
          
          // Total row
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              _shimmerBox(120, 16),
              _shimmerBox(140, 20),
            ],
          ),
          const SizedBox(height: 12),
          
          // Payment status badge
          _shimmerBox(120, 28, radius: 8),
        ],
      ),
    );
  }
}