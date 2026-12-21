import 'package:fl_chart/fl_chart.dart';
import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:intl/intl.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

import '../../../common/di/injector.dart';
import 'bloc/operator_dashboard_bloc.dart';
import 'bloc/operator_dashboard_event.dart';
import 'bloc/operator_dashboard_state.dart';

class OperatorDashboardScreen extends StatelessWidget {
  const OperatorDashboardScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return BlocProvider(
      create: (_) => getIt<OperatorDashboardBloc>()
        ..add(const OperatorDashboardFetched()),
      child: const _OperatorDashboardView(),
    );
  }
}

class _OperatorDashboardView extends StatelessWidget {
  const _OperatorDashboardView();

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final today = DateFormat('dd/MM/yyyy').format(DateTime.now());

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          "Bảng điều khiển",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      body: SafeArea(
        child: RefreshIndicator(
          onRefresh: () async {
            context
                .read<OperatorDashboardBloc>()
                .add(const OperatorDashboardFetched());
          },
          child: BlocBuilder<OperatorDashboardBloc, OperatorDashboardState>(
            builder: (context, state) {
              if (state.status == OperatorDashboardStatus.loading) {
                return const Center(child: CircularProgressIndicator());
              }

              if (state.status == OperatorDashboardStatus.failure) {
                return ListView(
                  physics: const AlwaysScrollableScrollPhysics(),
                  padding: const EdgeInsets.all(16),
                  children: [
                    Text(
                      'Lỗi tải dashboard: ${state.error ?? 'unknown'}',
                      style: const TextStyle(color: Colors.red),
                    ),
                    const SizedBox(height: 12),
                    ElevatedButton(
                      onPressed: () => context
                          .read<OperatorDashboardBloc>()
                          .add(const OperatorDashboardFetched()),
                      child: const Text('Thử lại'),
                    ),
                  ],
                );
              }

              final stats = state.stats;
              final double todayRevenue =
              (stats?.totalRevenue ?? 0).toDouble();
              final int todayTrips = stats?.totalTripsToday ?? 0;
              final int todayTickets = stats?.totalTicketsBookedToday ?? 0;
              final int activeVehicles = stats?.activeVehicles ?? 0;

              // API chưa trả chart series -> giữ tạm demo
              final weeklyRevenue = [10, 12, 8, 14, 9, 16, 13];

              return SingleChildScrollView(
                physics: const AlwaysScrollableScrollPhysics(),
                padding:
                const EdgeInsets.symmetric(horizontal: 20, vertical: 16),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      "Xin chào 👋",
                      style: context.textStyle18.copyWith(
                        fontWeight: FontWeight.w600,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      "Hôm nay: $today",
                      style: context.textStyle14.copyWith(color: Colors.grey[700]),
                    ),
                    const SizedBox(height: 24),

                    GridView.count(
                      crossAxisCount: 2,
                      shrinkWrap: true,
                      physics: const NeverScrollableScrollPhysics(),
                      mainAxisSpacing: 12,
                      crossAxisSpacing: 12,
                      childAspectRatio: 1.3,
                      children: [
                        _buildStatCard(
                          context,
                          "Doanh thu hôm nay",
                          "${NumberFormat('#,###').format(todayRevenue)}đ",
                          Icons.attach_money_rounded,
                          colorScheme.primary,
                        ),
                        _buildStatCard(
                          context,
                          "Chuyến hôm nay",
                          "$todayTrips",
                          Icons.directions_bus_rounded,
                          Colors.orangeAccent,
                        ),
                        _buildStatCard(
                          context,
                          "Vé đã đặt",
                          "$todayTickets",
                          Icons.confirmation_num_outlined,
                          Colors.teal,
                        ),
                        _buildStatCard(
                          context,
                          "Xe hoạt động",
                          "$activeVehicles",
                          Icons.local_shipping_rounded,
                          Colors.deepPurpleAccent,
                        ),
                      ],
                    ),

                    const SizedBox(height: 32),

                    Text(
                      "Doanh thu 7 ngày qua",
                      style: context.textStyle16.copyWith(fontWeight: FontWeight.w700),
                    ),
                    const SizedBox(height: 12),
                    Container(
                      height: 180,
                      padding: const EdgeInsets.all(12),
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
                      child: LineChart(
                        LineChartData(
                          gridData: FlGridData(show: false),
                          titlesData: FlTitlesData(
                            bottomTitles: AxisTitles(
                              sideTitles: SideTitles(
                                showTitles: true,
                                reservedSize: 24,
                                getTitlesWidget: (value, _) {
                                  const days = ['T2','T3','T4','T5','T6','T7','CN'];
                                  if (value.toInt() >= 0 && value.toInt() < days.length) {
                                    return Text(
                                      days[value.toInt()],
                                      style: context.textStyle12.copyWith(color: Colors.grey[700]),
                                    );
                                  }
                                  return const SizedBox();
                                },
                              ),
                            ),
                            leftTitles: AxisTitles(sideTitles: SideTitles(showTitles: false)),
                            rightTitles: AxisTitles(sideTitles: SideTitles(showTitles: false)),
                            topTitles: AxisTitles(sideTitles: SideTitles(showTitles: false)),
                          ),
                          borderData: FlBorderData(show: false),
                          lineBarsData: [
                            LineChartBarData(
                              isCurved: true,
                              color: colorScheme.primary,
                              barWidth: 3,
                              belowBarData: BarAreaData(
                                show: true,
                                color: colorScheme.primary.withValues(alpha: 0.15),
                              ),
                              spots: List.generate(
                                weeklyRevenue.length,
                                    (i) => FlSpot(i.toDouble(), weeklyRevenue[i].toDouble()),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),

                    const SizedBox(height: 32),

                  ],
                ),
              );
            },
          ),
        ),
      ),
    );
  }

  Widget _buildStatCard(BuildContext context, String title, String value, IconData icon, Color color) {
    return Container(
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
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(icon, color: color, size: 32),
          const SizedBox(height: 8),
          Text(
            title,
            textAlign: TextAlign.center,
            style: context.textStyle14.copyWith(color: Colors.grey[700]),
          ),
          const SizedBox(height: 4),
          Text(
            value,
            style: context.textStyle18.copyWith(
              fontWeight: FontWeight.w700,
              color: color,
            ),
          ),
        ],
      ),
    );
  }

  Widget _buildQuickAction(BuildContext context, String label, IconData icon, Color color, String route) {
    return GestureDetector(
      onTap: () => Navigator.pushNamed(context, route),
      child: Container(
        width: 155,
        padding: const EdgeInsets.symmetric(vertical: 16, horizontal: 14),
        decoration: BoxDecoration(
          color: color.withValues(alpha: 0.08),
          borderRadius: BorderRadius.circular(14),
        ),
        child: Row(
          children: [
            Icon(icon, color: color, size: 22),
            const SizedBox(width: 8),
            Expanded(
              child: Text(
                label,
                style: context.textStyle14.copyWith(
                  color: color,
                  fontWeight: FontWeight.w600,
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
