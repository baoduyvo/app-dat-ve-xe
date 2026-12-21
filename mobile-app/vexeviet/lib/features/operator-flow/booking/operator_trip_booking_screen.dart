import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';

import '../../../common/di/injector.dart';
import '../repositories/operator_repository.dart';
import 'bloc/operator_trip_bookings_bloc.dart';
import 'bloc/operator_trip_bookings_event.dart';
import 'bloc/operator_trip_bookings_state.dart';
import 'operator_booking_detail_screen.dart';

class OperatorTripBookingScreen extends StatelessWidget {
  final int tripId;
  final String routeTitle;

  const OperatorTripBookingScreen({
    super.key,
    required this.tripId,
    required this.routeTitle,
  });

  @override
  Widget build(BuildContext context) {
    final cs = Theme.of(context).colorScheme;
    final moneyFmt = NumberFormat('#,###');

    return BlocProvider(
      create: (_) => OperatorTripBookingsBloc(getIt<OperatorRepository>())
        ..add(OperatorTripBookingsFetched(tripId)),
      child: Scaffold(
        backgroundColor: cs.surface,
        appBar: AppBar(
          title: Text('Booking - $routeTitle'),
          centerTitle: true,
          backgroundColor: cs.surface,
          elevation: 0,
        ),
        body: BlocBuilder<OperatorTripBookingsBloc, OperatorTripBookingsState>(
          builder: (context, state) {
            if (state.status == OperatorTripBookingsStatus.loading ||
                state.status == OperatorTripBookingsStatus.initial) {
              return const Center(child: CircularProgressIndicator());
            }
            if (state.status == OperatorTripBookingsStatus.failure) {
              return Center(
                child: Padding(
                  padding: const EdgeInsets.all(16),
                  child: Text('Lỗi: ${state.error ?? 'unknown'}',
                      style: const TextStyle(color: Colors.redAccent)),
                ),
              );
            }

            if (state.bookings.isEmpty) {
              return const Center(child: Text('Không có booking'));
            }

            return ListView.builder(
              padding: const EdgeInsets.all(16),
              itemCount: state.bookings.length,
              itemBuilder: (_, i) {
                final b = state.bookings[i];
                final status = (b.status ?? '').toUpperCase();
                final color = _statusColor(status);

                return Container(
                  margin: const EdgeInsets.only(bottom: 12),
                  padding: const EdgeInsets.all(14),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(16),
                    boxShadow: [
                      BoxShadow(
                        color: Colors.black.withValues(alpha: 0.05),
                        blurRadius: 8,
                        offset: const Offset(0, 3),
                      ),
                    ],
                  ),
                  child: InkWell(
                    onTap: () {
                      final id = b.id ?? 0;
                      Navigator.push(
                        context,
                        MaterialPageRoute(
                          builder: (_) => OperatorBookingDetailScreen(bookingId: id),
                        ),
                      );
                    },
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceBetween,
                          children: [
                            Expanded(
                              child: Text(
                                b.bookingCode ?? '---',
                                style: const TextStyle(
                                  fontSize: 16,
                                  fontWeight: FontWeight.w800,
                                ),
                                overflow: TextOverflow.ellipsis,
                              ),
                            ),
                            Container(
                              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                              decoration: BoxDecoration(
                                color: color.withValues(alpha: 0.12),
                                borderRadius: BorderRadius.circular(12),
                              ),
                              child: Text(
                                status.isEmpty ? '---' : status,
                                style: TextStyle(
                                  color: color,
                                  fontWeight: FontWeight.w700,
                                ),
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 6),
                        Text('Khách: ${b.passengerName ?? '---'} • ${b.passengerPhone ?? '---'}'),
                        Text('Ghế: ${b.seatNumbers ?? '---'}'),
                        Text('Giá: \$ ${moneyFmt.format(b.totalPrice ?? 0)}'),
                        const SizedBox(height: 6),
                        Text('Khởi hành: ${b.departureText}'),
                      ],
                    ),
                  ),
                );
              },
            );
          },
        ),
      ),
    );
  }

  Color _statusColor(String status) {
    switch (status) {
      case 'CONFIRMED':
        return Colors.green;
      case 'PENDING':
        return Colors.orange;
      case 'COMPLETED':
        return Colors.blue;
      case 'CANCELLED':
        return Colors.redAccent;
      default:
        return Colors.grey;
    }
  }
}
