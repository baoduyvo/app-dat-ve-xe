import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/format_number_money_ext.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/pickup_dropoff_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_search_response.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/status/trip_pickup_dropoff_loading.dart';

class TripPickupDropoffScreen extends StatefulWidget {
  final TripSearchResponse trip;
  final List<String> selectedSeats;
  final double totalPrice;

  const TripPickupDropoffScreen({
    super.key,
    required this.trip,
    required this.selectedSeats,
    required this.totalPrice,
  });

  @override
  State<TripPickupDropoffScreen> createState() =>
      _TripPickupDropoffScreenState();
}

class _TripPickupDropoffScreenState extends State<TripPickupDropoffScreen> {
  PickupDropoffResponse? _selectedPickupPoint;
  PickupDropoffResponse? _selectedDropoffPoint;

  @override
  void initState() {
    super.initState();
    context.read<BookingTicketBloc>().add(
      GetPickupDropoffEvent(widget.trip.tripId),
    );
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return AppScaffold(
      appBar: AppBar(
        title: Text(
          context.tr("pickup_dropoff_title"),
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        elevation: 0,
        backgroundColor: colorScheme.surface,
        leading: IconButton(
          icon: const Icon(Icons.arrow_back),
          onPressed: () => Navigator.pop(context, true),
        ),
      ),
      body: Column(
        children: [
          Expanded(
            child: SingleChildScrollView(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  // Thông tin chuyến đi
                  _buildTripSummary(colorScheme),
                  const SizedBox(height: 24),

                  // Điểm đón
                  _buildSectionTitle(
                    context.tr("pickup_point_title"),
                    Icons.location_on,
                    colorScheme.primary,
                  ),
                  const SizedBox(height: 12),
                  BlocBuilder<BookingTicketBloc, BookingTicketState>(
                    builder: (__, state) {
                      return _buildLocationList(
                        isLoading: state.isLoading,
                        isEmpty: state.pickupPoints.isEmpty,
                        points: state.pickupPoints,
                        selectedPoint: _selectedPickupPoint,
                        onSelect: (point) {
                          setState(() => _selectedPickupPoint = point);
                        },
                        colorScheme: colorScheme,
                      );
                    },
                  ),
                  const SizedBox(height: 24),

                  // Điểm trả
                  _buildSectionTitle(
                    context.tr("dropoff_point_title"),
                    Icons.flag,
                    colorScheme.error,
                  ),
                  const SizedBox(height: 12),
                  BlocBuilder<BookingTicketBloc, BookingTicketState>(
                    builder: (__, state) {
                      return _buildLocationList(
                        isLoading: state.isLoading,
                        isEmpty: state.dropoffPoints.isEmpty,
                        points: state.dropoffPoints,
                        selectedPoint: _selectedDropoffPoint,
                        onSelect: (point) {
                          setState(() => _selectedDropoffPoint = point);
                        },
                        colorScheme: colorScheme,
                      );
                    },
                  ),
                ],
              ),
            ),
          ),

          // Footer
          _buildFooter(colorScheme),
        ],
      ),
    );
  }

  Widget _buildTripSummary(ColorScheme colorScheme) {
    return AppCard(
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 12,
                  vertical: 6,
                ),
                decoration: BoxDecoration(
                  color: colorScheme.primary.withValues(alpha: 0.1),
                  borderRadius: BorderRadius.circular(8),
                ),
                child: Text(
                  "${widget.selectedSeats.length} ${context.tr("seat_count")}",
                  style: context.textStyle14.copyWith(
                    fontWeight: FontWeight.w600,
                    color: colorScheme.primary,
                  ),
                ),
              ),
              const Spacer(),
              Text(
                widget.totalPrice.formatVND,
                style: context.textStyle18.copyWith(
                  fontWeight: FontWeight.w700,
                  color: colorScheme.primary,
                ),
              ),
            ],
          ),
          const SizedBox(height: 12),
          Row(
            children: [
              Icon(
                Icons.directions_bus_rounded,
                color: Colors.grey[600],
                size: 20,
              ),
              const SizedBox(width: 8),
              Expanded(
                child: Text(
                  "${widget.trip.from} → ${widget.trip.to}",
                  style: context.textStyle14.copyWith(
                    fontWeight: FontWeight.w600,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 8),
          Row(
            children: [
              Icon(Icons.access_time, color: Colors.grey[600], size: 20),
              const SizedBox(width: 8),
              Text(
                widget.trip.departureTime,
                style: context.textStyle14.copyWith(color: Colors.grey[700]),
              ),
            ],
          ),
        ],
      ),
    );
  }

  Widget _buildSectionTitle(String title, IconData icon, Color color) {
    return Row(
      children: [
        Container(
          padding: const EdgeInsets.all(8),
          decoration: BoxDecoration(
            color: color.withValues(alpha: 0.1),
            borderRadius: BorderRadius.circular(8),
          ),
          child: Icon(icon, color: color, size: 20),
        ),
        const SizedBox(width: 12),
        Text(
          title,
          style: context.textStyle16.copyWith(fontWeight: FontWeight.w700),
        ),
      ],
    );
  }

  Widget _buildLocationList({
    required bool isLoading,
    required bool isEmpty,
    required List<PickupDropoffResponse> points,
    required PickupDropoffResponse? selectedPoint,
    required Function(PickupDropoffResponse) onSelect,
    required ColorScheme colorScheme,
  }) {
    if (isLoading) {
      return const TripPickupDropoffLoading(itemCount: 5);
    }

    if (isEmpty) {
      return Container(
        padding: const EdgeInsets.all(24),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(12),
        ),
        child: Center(
          child: Column(
            children: [
              Icon(Icons.location_off, size: 48, color: Colors.grey[400]),
              const SizedBox(height: 12),
              Text(
                context.tr("no_pickup_dropoff"),
                style: context.textStyle14.copyWith(color: Colors.grey[600]),
              ),
            ],
          ),
        ),
      );
    }

    return Column(
      children: points.map((point) {
        final isSelected = selectedPoint == point;
        return Padding(
          padding: const EdgeInsets.only(bottom: 8),
          child: InkWell(
            onTap: () => onSelect(point),
            borderRadius: BorderRadius.circular(12),
            child: Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: isSelected
                    ? colorScheme.primary.withValues(alpha: 0.1)
                    : Colors.white,
                borderRadius: BorderRadius.circular(12),
                border: Border.all(
                  color: isSelected
                      ? colorScheme.primary
                      : Colors.grey.withValues(alpha: 0.2),
                  width: 1,
                ),
              ),
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Icon(
                    isSelected
                        ? Icons.radio_button_checked
                        : Icons.radio_button_unchecked,
                    color: isSelected ? colorScheme.primary : Colors.grey[400],
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          point.name,
                          style: context.textStyle14.copyWith(
                            fontWeight: FontWeight.w600,
                            color: Colors.grey[800],
                          ),
                          maxLines: 1,
                          overflow: TextOverflow.ellipsis,
                        ),
                        Text(
                          point.address,
                          style: context.textStyle12.copyWith(
                            fontWeight: FontWeight.w400,
                            color: Colors.grey[600],
                          ),
                          maxLines: 2,
                          overflow: TextOverflow.ellipsis,
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
          ),
        );
      }).toList(),
    );
  }

  Widget _buildFooter(ColorScheme colorScheme) {
    final canProceed =
        _selectedPickupPoint != null && _selectedDropoffPoint != null;

    return Container(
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
      child: SafeArea(
        top: false,
        child: AppButton(
          label: context.tr("continue"),
          onPressed: canProceed
              ? () {
                  Navigator.pushNamed(
                    context,
                    AppRouter.bookingConfirm,
                    arguments: {
                      'trip': widget.trip,
                      'selectedSeats': widget.selectedSeats,
                      'totalPrice': widget.totalPrice,
                      'pickup': _selectedPickupPoint,
                      'dropoff': _selectedDropoffPoint,
                    },
                  );
                }
              : null,
        ),
      ),
    );
  }
}
