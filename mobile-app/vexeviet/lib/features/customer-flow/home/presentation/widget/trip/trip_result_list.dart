import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/status/trip_result_loading.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/status/trip_result_message.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/trip/trip_result_cart.dart';

class TripResultList extends StatelessWidget {
  const TripResultList({super.key});

  @override
  Widget build(BuildContext context) {
    return BlocBuilder<BookingTicketBloc, BookingTicketState>(
      builder: (__, state) {
        final trips = state.searchTrip.trips;

        if (state.searchTrip.result == SearchTripResult.initial) {
          return const Center(child: TripResultLoading(itemCount: 10));
        }

        if (state.searchTrip.result == SearchTripResult.loading) {
          return const Center(child: TripResultLoading(itemCount: 10));
        }

        if (state.searchTrip.result == SearchTripResult.error) {
          return Center(
            child: TripResultMessage(message: state.errorMessage),
          );
        }

        if (trips.isEmpty) {
          return Center(
            child: TripResultMessage(
              message: 'Không tìm thấy chuyến phù hợp.',
            ),
          );
        }

        return ListView.builder(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 16),
          itemCount: trips.length,
          itemBuilder: (__, index) {
            return TripResultCart(trip: trips[index]);
          },
        );
      },
    );
  }
}
