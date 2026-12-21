import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/seat_instances_status.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/seat_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_seats_response.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/status/trip_seat_loading.dart';

class TripSeatsSelector extends StatefulWidget {
  final List<SeatResponse> selectedSeats;
  final Function(SeatResponse seat) toggleSeat;

  const TripSeatsSelector({
    super.key,
    required this.selectedSeats,
    required this.toggleSeat,
  });

  @override
  State<TripSeatsSelector> createState() => _TripSeatsSelectorState();
}

class _TripSeatsSelectorState extends State<TripSeatsSelector>
    with TickerProviderStateMixin {
  TabController? _tabController;

  Color? backgroundColor;
  Color? borderColor;
  Color? textColor;

  @override
  void initState() {
    super.initState();
    _initController(widget.selectedSeats.length);
  }

  @override
  void dispose() {
    _tabController?.dispose();
    super.dispose();
  }

  void _initController(int length) {
    _tabController?.dispose();
    _tabController = TabController(length: length, vsync: this);
  }

  Color _resolveColor(SeatResponse seat, ColorScheme scheme) {
    if (seat.status == SeatInstancesStatus.held && !seat.heldByMe) {
      return Colors.purple;
    }
    return seat.status.color(scheme);
  }

  void _listenRealtimeUpdates(BookingTicketState state) {
    // Handle single seat update
    if (state.lastRealtimeUpdate != null) {
      final update = state.lastRealtimeUpdate!;

      String message = '';
      switch (update.messageType) {
        case 'SEAT_HELD':
          message = '🔒 Ghế ${update.seatNumber} vừa được giữ bởi khách khác';
          break;
        case 'SEAT_RELEASED':
          message = '✅ Ghế ${update.seatNumber} đã được trả lại';
          break;
        case 'SEAT_BOOKED':
          message = '🎫 Ghế ${update.seatNumber} đã được đặt';
          break;
      }

      if (message.isNotEmpty) {
        ToastHelper.showInfoToast(context, message);
      }
    }

    // Handle batch update
    if (state.lastBatchUpdate != null) {
      final batch = state.lastBatchUpdate!;
      final seatNumbers = batch.seats.map((s) => s.seatNumber).join(', ');

      String action = '';
      switch (batch.action) {
        case 'HOLD':
          action = 'đã được giữ';
          break;
        case 'RELEASE':
          action = 'đã được trả lại';
          break;
        case 'BOOK':
          action = 'đã được đặt';
          break;
      }

      ToastHelper.showInfoToast(context, 'Ghế $seatNumbers $action');
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return BlocConsumer<BookingTicketBloc, BookingTicketState>(
      listenWhen: (prev, curr) {
        return prev.lastRealtimeUpdate != curr.lastRealtimeUpdate ||
            prev.lastBatchUpdate != curr.lastBatchUpdate;
      },
      listener: (__, state) => _listenRealtimeUpdates(state),
      builder: (__, state) {
        if (state.getTripDetailStatus == GetTripDetailStatus.loading) {
          return Expanded(child: const TripSeatLoading());
        }

        final tripSeats = state.tripSeats;

        if (_tabController == null ||
            _tabController!.length != tripSeats.floors.length) {
          _initController(tripSeats.floors.length);
        }

        return Expanded(
          child: Column(
            children: [
              _buildSeatLegend(colorScheme),
              const SizedBox(height: 8),

              if (tripSeats.floors.length > 1) _buildTabbar(tripSeats),

              Expanded(
                child: TabBarView(
                  controller: _tabController,
                  children: tripSeats.floors.map((floor) {
                    return ListView.builder(
                      padding: const EdgeInsets.all(16),
                      itemCount: (floor.seats.length / 4).ceil(),
                      itemBuilder: (_, idx) {
                        final start = idx * 4;
                        final rowSeats = floor.seats
                            .skip(start)
                            .take(4)
                            .toList();

                        return Padding(
                          padding: const EdgeInsets.symmetric(vertical: 6),
                          child: Row(
                            children: [
                              Expanded(
                                child: Row(
                                  children: [
                                    if (rowSeats.isNotEmpty)
                                      _buildSeat(rowSeats[0]),
                                    if (rowSeats.length > 1) ...[
                                      const SizedBox(width: 8),
                                      _buildSeat(rowSeats[1]),
                                    ],
                                  ],
                                ),
                              ),

                              const SizedBox(width: 56),

                              Expanded(
                                child: Row(
                                  children: [
                                    if (rowSeats.length > 2)
                                      _buildSeat(rowSeats[2]),
                                    if (rowSeats.length > 3) ...[
                                      const SizedBox(width: 8),
                                      _buildSeat(rowSeats[3]),
                                    ],
                                  ],
                                ),
                              ),
                            ],
                          ),
                        );
                      },
                    );
                  }).toList(),
                ),
              ),
            ],
          ),
        );
      },
    );
  }

  Widget _buildSeat(SeatResponse seat) {
    final colorScheme = Theme.of(context).colorScheme;
    final seatColor = _resolveColor(seat, colorScheme);

    final isSelected = widget.selectedSeats.contains(seat);
    final status = seat.status;

    final bg = isSelected
        ? colorScheme.primary
        : seatColor.withValues(alpha: 0.15);

    final border = isSelected ? colorScheme.primary : seatColor;
    final textColor = isSelected ? Colors.white : seatColor;

    final isClickable = status == SeatInstancesStatus.available;

    return Expanded(
      child: GestureDetector(
        onTap: isClickable ? () => widget.toggleSeat(seat) : null,
        child: AnimatedContainer(
          height: 48,
          duration: const Duration(milliseconds: 200),
          decoration: BoxDecoration(
            color: bg,
            borderRadius: BorderRadius.circular(10),
            border: Border.all(color: border),
          ),
          child: Center(
            child: Text(
              seat.seatNumber,
              style: context.textStyle14.copyWith(
                fontWeight: FontWeight.w600,
                color: textColor,
              ),
            ),
          ),
        ),
      ),
    );
  }

  Widget _buildTabbar(TripSeatsResponse tripSeats) {
    final colorScheme = Theme.of(context).colorScheme;

    return Container(
      margin: const EdgeInsets.symmetric(horizontal: 16),
      decoration: BoxDecoration(
        color: colorScheme.surface,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: colorScheme.outline.withValues(alpha: 0.2)),
      ),
      child: TabBar(
        controller: _tabController,
        labelColor: Colors.white,
        unselectedLabelColor: colorScheme.onSurface,
        indicator: BoxDecoration(
          color: colorScheme.primary,
          borderRadius: BorderRadius.circular(10),
        ),
        indicatorSize: TabBarIndicatorSize.tab,
        dividerColor: Colors.transparent,
        labelStyle: context.textStyle14.copyWith(fontWeight: FontWeight.w600),
        unselectedLabelStyle: context.textStyle14,
        tabs: tripSeats.floors.asMap().entries.map((entry) {
          return Tab(text: 'Tầng ${entry.key + 1}');
        }).toList(),
      ),
    );
  }

  Widget _buildSeatLegend(ColorScheme colorScheme) {
    Widget item(SeatInstancesStatus status) {
      return Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: 14,
            height: 14,
            decoration: BoxDecoration(
              color: status.color(colorScheme),
              borderRadius: BorderRadius.circular(4),
            ),
          ),
          const SizedBox(width: 6),
          Text(status.label()),
        ],
      );
    }

    Widget itemHelpCustom(Color color, String label) {
      return Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Container(
            width: 14,
            height: 14,
            decoration: BoxDecoration(
              color: color,
              borderRadius: BorderRadius.circular(4),
            ),
          ),
          const SizedBox(width: 6),
          Text(label),
        ],
      );
    }

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
      child: Wrap(
        spacing: 16,
        runSpacing: 8,
        children: [
          item(SeatInstancesStatus.available),
          itemHelpCustom(Colors.orange, "Đang giữ (của bạn)"),
          itemHelpCustom(Colors.purple, "Đang giữ (người khác)"),
          item(SeatInstancesStatus.booked),
          item(SeatInstancesStatus.disabled),
        ],
      ),
    );
  }
}
