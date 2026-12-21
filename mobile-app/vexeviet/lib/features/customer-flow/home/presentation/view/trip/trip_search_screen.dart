import 'package:easy_localization/easy_localization.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_scaffold.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/trip_search_request.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/trip/trip_result_list.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/widget/trip/trip_search_card.dart';

class TripSearchScreen extends StatefulWidget {
  final TripSearchRequest request;

  const TripSearchScreen({super.key, required this.request});

  @override
  State<TripSearchScreen> createState() => _TripSearchScreenState();
}

class _TripSearchScreenState extends State<TripSearchScreen> {
  @override
  initState() {
    super.initState();
    context.read<BookingTicketBloc>().add(SearchTripEvent(widget.request));
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return AppScaffold(
      appBar: AppBar(
        title: Text(
          context.tr("trip_search_title"),
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        elevation: 0,
        backgroundColor: colorScheme.surface,
      ),
      body: Column(
        children: [
          const SizedBox(height: 12),

          // Search Card
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: TripSearchCard(request: widget.request),
          ),

          const SizedBox(height: 12),

          // Results
          Expanded(child: TripResultList()),
        ],
      ),
    );
  }
}
