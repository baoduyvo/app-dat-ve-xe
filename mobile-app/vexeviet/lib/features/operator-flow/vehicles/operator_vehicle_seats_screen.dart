import 'package:flutter/material.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

import '../../../common/di/injector.dart';
import '../models/operator_vehicle_seat.dart';
import '../repositories/operator_repository.dart';

class OperatorVehicleSeatsScreen extends StatefulWidget {
  final int vehicleId;
  final String title;

  const OperatorVehicleSeatsScreen({
    super.key,
    required this.vehicleId,
    required this.title,
  });

  @override
  State<OperatorVehicleSeatsScreen> createState() => _OperatorVehicleSeatsScreenState();
}

class _OperatorVehicleSeatsScreenState extends State<OperatorVehicleSeatsScreen> {
  late Future<List<OperatorVehicleSeat>> _future;

  @override
  void initState() {
    super.initState();
    _future = getIt<OperatorRepository>().getVehicleSeats(widget.vehicleId);
  }

  Future<void> _refresh() async {
    setState(() {
      _future = getIt<OperatorRepository>().getVehicleSeats(widget.vehicleId);
    });
    await _future;
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          'Ghế xe: ${widget.title}',
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      body: FutureBuilder<List<OperatorVehicleSeat>>(
        future: _future,
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }
          if (snapshot.hasError) {
            return RefreshIndicator(
              onRefresh: _refresh,
              child: ListView(
                physics: const AlwaysScrollableScrollPhysics(),
                padding: const EdgeInsets.all(16),
                children: [
                  const SizedBox(height: 24),
                  Text(
                    'Lỗi tải ghế: ${snapshot.error}',
                    style: context.textStyle14.copyWith(color: Colors.redAccent),
                  ),
                  const SizedBox(height: 12),
                  ElevatedButton(
                    onPressed: _refresh,
                    child: const Text('Thử lại'),
                  ),
                ],
              ),
            );
          }

          final seats = snapshot.data ?? const <OperatorVehicleSeat>[];

          if (seats.isEmpty) {
            return RefreshIndicator(
              onRefresh: _refresh,
              child: ListView(
                physics: const AlwaysScrollableScrollPhysics(),
                padding: const EdgeInsets.all(16),
                children: const [
                  SizedBox(height: 48),
                  Center(child: Text('Chưa có dữ liệu ghế')),
                ],
              ),
            );
          }

          return RefreshIndicator(
            onRefresh: _refresh,
            child: GridView.builder(
              physics: const AlwaysScrollableScrollPhysics(),
              padding: const EdgeInsets.all(16),
              gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
                crossAxisCount: 4,
                mainAxisSpacing: 10,
                crossAxisSpacing: 10,
                childAspectRatio: 1.2,
              ),
              itemCount: seats.length,
              itemBuilder: (_, i) {
                final s = seats[i];
                final status = s.status.toLowerCase();

                final bool isBooked = status == 'booked' || status == 'unavailable';
                final bg = isBooked
                    ? Colors.grey.withValues(alpha: 0.2)
                    : Colors.green.withValues(alpha: 0.15);
                final border = isBooked ? Colors.grey : Colors.green;
                final textColor = isBooked ? Colors.grey[700]! : Colors.green[800]!;

                return Container(
                  alignment: Alignment.center,
                  decoration: BoxDecoration(
                    color: bg,
                    borderRadius: BorderRadius.circular(12),
                    border: Border.all(color: border.withValues(alpha: 0.5)),
                  ),
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Text(
                        s.code,
                        style: context.textStyle16.copyWith(
                          fontWeight: FontWeight.w700,
                          color: textColor,
                        ),
                      ),
                      const SizedBox(height: 2),
                      Text(
                        isBooked ? 'Đã đặt' : 'Trống',
                        style: context.textStyle12.copyWith(color: textColor),
                      ),
                    ],
                  ),
                );
              },
            ),
          );
        },
      ),
    );
  }
}
