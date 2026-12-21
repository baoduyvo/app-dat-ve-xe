import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/extensions/format_number_money_ext.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/helpers/date_formatter_helper.dart';
import 'package:vexeviet/common/helpers/toast_helper.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_dialog.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/seat_instances_status.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/hold_seats_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/floor_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/seat_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_search_response.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';
import 'package:vexeviet/common/blocs/hold-countdown/hold_countdown_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/trip/trip_seats_selector.dart';

class TripDetailScreen extends StatefulWidget {
  final TripSearchResponse trip;

  const TripDetailScreen({super.key, required this.trip});

  @override
  State<TripDetailScreen> createState() => _TripDetailScreenState();
}

class _TripDetailScreenState extends State<TripDetailScreen> {
  double _totalPriceInit = 0;
  int _countSeatsHelpInit = 0;

  final List<String> _selectedSeatNumbersInit = [];

  final List<SeatResponse> _selectedSeats = [];

  final List<SeatResponse> _heldSeats = [];

  @override
  void initState() {
    super.initState();
    final tripId = widget.trip.tripId;

    context.read<BookingTicketBloc>().add(GetSeatsByTripEvent(tripId));
    context.read<BookingTicketBloc>().add(SubscribeToTripSeatsEvent(tripId));
  }

  @override
  void dispose() {
    context.read<BookingTicketBloc>().add(
      UnsubscribeFromTripSeatsEvent(widget.trip.tripId),
    );
    super.dispose();
  }

  void _listenGetTripDetailSucess(List<FloorResponse> floors) {
    final seats = floors
        .expand(
          (floor) => floor.seats.where(
            (seat) =>
                (seat.heldByMe && seat.status == SeatInstancesStatus.held),
          ),
        )
        .toList();

    if (seats.isEmpty) return;

    final price = seats.map((seat) => seat.price).reduce((a, b) => a + b);
    final totalPrice = double.tryParse(price.toString()) ?? 0;

    setState(() {
      _heldSeats.clear();
      _heldSeats.addAll(seats);

      _countSeatsHelpInit = seats.length;
      _totalPriceInit = totalPrice;
      _selectedSeatNumbersInit.addAll(seats.map((seat) => seat.seatNumber));
    });
  }

  void _toggleSeat(SeatResponse seat) {
    final isSelected = _selectedSeats.any(
      (s) => s.seatInstanceId == seat.seatInstanceId,
    );

    if (!isSelected) {
      final totalAfterAdd = _countSeatsHelpInit + _selectedSeats.length + 1;
      if (totalAfterAdd > 10) {
        ToastHelper.showErrorToast(
          context,
          context.tr("hold_seat_limit_error"),
        );
        return;
      }
    }

    setState(() {
      if (isSelected) {
        _selectedSeats.removeWhere(
          (s) => s.seatInstanceId == seat.seatInstanceId,
        );
      } else {
        _selectedSeats.add(seat);
      }
    });
  }

  double _calculateTotal() {
    if (_selectedSeats.isEmpty) return _totalPriceInit;

    final price = _selectedSeats
        .map((seat) => seat.price)
        .reduce((a, b) => a + b);

    final totalPrice = double.tryParse(price.toString()) ?? 0;
    return totalPrice + _totalPriceInit;
  }

  void _holdSeats() {
    final selectedSeats = _selectedSeats
        .map((seat) => seat.seatNumber)
        .toList();

    if (_selectedSeatNumbersInit.isNotEmpty) {
      selectedSeats.addAll(_selectedSeatNumbersInit);
    }

    final holdSeatsRequest = HoldSeatsRequest(
      tripId: widget.trip.tripId,
      seatNumbers: selectedSeats,
    );
    context.read<BookingTicketBloc>().add(HoldSeatsEvent(holdSeatsRequest));
  }

  Future<void> _listenHoldSeatsStatus(BookingTicketState state) async {
    if (state.holdSeatsStatus == HoldSeatsStatus.failure) {
      ToastHelper.showErrorToast(
        context,
        context.tr("hold_seat_error", namedArgs: {'error': state.errorMessage}),
      );
      return;
    }

    if (state.holdSeatsStatus == HoldSeatsStatus.success) {
      _startHoldCountdown(state);
      final result = await Navigator.pushNamed(
        context,
        AppRouter.tripPickupDropoff,
        arguments: {
          'trip': widget.trip,
          'selectedSeats': state.holdSeats.seats,
          'totalPrice': _calculateTotal(),
        },
      );
      if (result is bool && result) {
        // Refresh seat layout
        if (!mounted) return;
        // context.read<BookingTicketBloc>().add(
        //   GetSeatsByTripEvent(widget.trip.tripId),
        // );
      }
    }
  }

  void _startHoldCountdown(BookingTicketState state) {
    try {
      final holdUntilUtc = DateTime.parse(state.holdSeats.heldUntil).toUtc();
      final nowUtc = DateTime.now().toUtc();

      final seconds = holdUntilUtc.difference(nowUtc).inSeconds;
      if (seconds <= 0) return;

      context.read<HoldCountdownBloc>().add(StartHoldCountdown(seconds));
    } catch (e) {
      ToastHelper.showErrorToast(context, context.tr("hold_time_error"));
    }
  }

  void _releaseHeldSeats() {
    if (_heldSeats.isEmpty) return;

    showDialog(
      context: context,
      barrierDismissible: false,
      builder: (__) => AppDialog(
        type: AppDialogType.info,
        title: context.tr("release_seat_title"),
        description: context.tr(
          "release_seat_confirm",
          namedArgs: {'count': _heldSeats.length.toString()},
        ),
        cancelText: context.tr("no"),
        confirmText: context.tr("cancel"),
        onCancel: () {
          Navigator.pop(context);
        },
        onConfirm: () {
          Navigator.pop(context);
          _releaseHeldSeatsConfirm();
        },
      ),
    );
  }

  void _releaseHeldSeatsConfirm() {
    final seatNumbers = _heldSeats.map((seat) => seat.seatNumber).toList();

    context.read<BookingTicketBloc>().add(
      ReleaseSeatsEvent(tripId: widget.trip.tripId, seatNumbers: seatNumbers),
    );
  }

  void _listenReleaseSeatsStatus(BookingTicketState state) {
    if (state.releaseSeatsStatus == ReleaseSeatsStatus.failure) {
      ToastHelper.showErrorToast(
        context,
        context.tr("release_seat_error", namedArgs: {'error': state.errorMessage}),
      );
      return;
    }

    if (state.releaseSeatsStatus == ReleaseSeatsStatus.success) {
      LoggerHelper.info('Đã huỷ giữ ghế thành công');

      // Refresh seat layout
      context.read<BookingTicketBloc>().add(
        GetSeatsByTripEvent(widget.trip.tripId),
      );

      // Clear held seats
      setState(() {
        _heldSeats.clear();
        _countSeatsHelpInit = 0;
        _totalPriceInit = 0;
        _selectedSeatNumbersInit.clear();
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final trip = widget.trip;

    return AppScaffold(
      appBar: AppBar(
        title: Text(
          context.tr("trip_detail_title"),
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        elevation: 0,
        backgroundColor: colorScheme.surface,
        actions: [
          if (_heldSeats.isNotEmpty) ...[
            BlocConsumer<BookingTicketBloc, BookingTicketState>(
              listenWhen: (prev, curr) {
                return prev.releaseSeatsStatus == ReleaseSeatsStatus.loading &&
                    curr.releaseSeatsStatus == ReleaseSeatsStatus.success;
              },
              listener: (__, state) {
                _listenReleaseSeatsStatus(state);
              },
              builder: (__, state) {
                return IconButton(
                  icon: const Icon(Icons.delete_outline),
                  tooltip: context.tr("release_seat_title"),
                  onPressed: _releaseHeldSeats,
                );
              },
            ),
            const SizedBox(width: 16),
          ],
        ],
      ),
      body: BlocConsumer<BookingTicketBloc, BookingTicketState>(
        listenWhen: (prev, curr) {
          return prev.getTripDetailStatus == GetTripDetailStatus.loading &&
              curr.getTripDetailStatus == GetTripDetailStatus.success;
        },
        listener: (__, state) {
          _listenGetTripDetailSucess(state.tripSeats.floors);
        },
        builder: (context, state) {
          return Column(
            children: [
              // Trip Info Card
              Container(
                margin: const EdgeInsets.all(16),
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
                    Text(
                      trip.operatorsName ?? context.tr("trip_detail_operator"),
                      style: context.textStyle18.copyWith(
                        fontWeight: FontWeight.w700,
                        color: colorScheme.primary,
                      ),
                    ),
                    const SizedBox(height: 8),
                    Row(
                      children: [
                        Icon(
                          Icons.directions_bus_rounded,
                          color: colorScheme.primary,
                          size: 28,
                        ),
                        const SizedBox(width: 8),
                        Expanded(
                          child: Text(
                            "${trip.from} → ${trip.to}",
                            style: context.textStyle16.copyWith(
                              fontWeight: FontWeight.w600,
                            ),
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          "${context.tr("trip_detail_time")}: ${DateFormatterHelper.formatIsoDateTime(trip.departureTime)} (${trip.duration})",
                          style: context.textStyle14.copyWith(
                            color: Colors.grey[700],
                          ),
                        ),
                        Text(
                          "${context.tr("trip_detail_type")}: ${trip.vehicleType}",
                          style: context.textStyle14.copyWith(
                            color: Colors.grey[700],
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),

              // Seat Selector Title
              TripSeatsSelector(
                selectedSeats: _selectedSeats,
                toggleSeat: _toggleSeat,
              ),

              // Footer - total + button
              Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 20,
                  vertical: 16,
                ),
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
                  child: Column(
                    spacing: 12,
                    children: [
                      Text(
                        "${context.tr("trip_detail_note")}",
                        style: context.textStyle12.copyWith(
                          color: Colors.grey[600],
                        ),
                      ),
                      Row(
                        mainAxisAlignment: MainAxisAlignment.spaceBetween,
                        children: [
                          Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text(
                                context.tr("trip_detail_total"),
                                style: context.textStyle14.copyWith(
                                  color: Colors.grey[700],
                                ),
                              ),
                              Text(
                                _calculateTotal().formatVND,
                                style: context.textStyle20.copyWith(
                                  fontWeight: FontWeight.w700,
                                  color: colorScheme.primary,
                                ),
                              ),
                            ],
                          ),
                          BlocConsumer<BookingTicketBloc, BookingTicketState>(
                            listenWhen: (prev, curr) {
                              return prev.holdSeatsStatus !=
                                  curr.holdSeatsStatus;
                            },
                            listener: (__, state) {
                              _listenHoldSeatsStatus(state);
                            },
                            builder: (__, state) {
                              final isLoading =
                                  state.holdSeatsStatus ==
                                  HoldSeatsStatus.loading;

                              return SizedBox(
                                width: 160,
                                child: AppButton(
                                  isLoading: isLoading,
                                  label: context.tr("trip_detail_confirm"),
                                  onPressed:
                                      _countSeatsHelpInit +
                                              _selectedSeats.length <=
                                          0
                                      ? null
                                      : _holdSeats,
                                ),
                              );
                            },
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ),
            ],
          );
        },
      ),
    );
  }
}
