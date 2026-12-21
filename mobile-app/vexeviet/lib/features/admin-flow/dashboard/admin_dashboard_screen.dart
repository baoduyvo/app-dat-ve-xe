import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:fl_chart/fl_chart.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';
import 'package:vexeviet/common/widgets/app_button.dart';
import 'package:vexeviet/common/widgets/app_card.dart';
import 'package:vexeviet/common/widgets/app_loader.dart';

class AdminDashboardScreen extends StatefulWidget {
  const AdminDashboardScreen({super.key});

  @override
  State<AdminDashboardScreen> createState() => _AdminDashboardScreenState();
}

class _AdminDashboardScreenState extends State<AdminDashboardScreen> {
  bool _isLoading = true;

  final _summary = {
    "users": 15240,
    "operators": 120,
    "routes": 450,
    "bookings": 89350,
  };

  final _revenueData = [
    {"month": "Jan", "value": 15},
    {"month": "Feb", "value": 22},
    {"month": "Mar", "value": 28},
    {"month": "Apr", "value": 31},
    {"month": "May", "value": 25},
    {"month": "Jun", "value": 40},
    {"month": "Jul", "value": 37},
    {"month": "Aug", "value": 42},
    {"month": "Sep", "value": 46},
    {"month": "Oct", "value": 50},
    {"month": "Nov", "value": 58},
    {"month": "Dec", "value": 61},
  ];

  @override
  void initState() {
    super.initState();
    Future.delayed(const Duration(milliseconds: 800), () {
      setState(() => _isLoading = false);
    });
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final currency = NumberFormat('#,###');

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          "Tổng quan hệ thống",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        backgroundColor: colorScheme.surface,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        centerTitle: true,
      ),
      body: _isLoading
          ? const Center(child: AppLoader(message: "Đang tải dữ liệu..."))
          : RefreshIndicator(
              onRefresh: () async {
                setState(() => _isLoading = true);
                await Future.delayed(const Duration(seconds: 1));
                setState(() => _isLoading = false);
              },
              child: SingleChildScrollView(
                padding: const EdgeInsets.all(16),
                physics: const AlwaysScrollableScrollPhysics(),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      "Thống kê nhanh",
                      style: context.textStyle16.copyWith(
                        fontWeight: FontWeight.w700,
                        color: Colors.grey[800],
                      ),
                    ),
                    const SizedBox(height: 12),

                    // --- Summary Cards ---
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
                          Icons.people_alt_rounded,
                          "Người dùng",
                          _summary["users"]!,
                          Colors.blue,
                        ),
                        _buildStatCard(
                          context,
                          Icons.business_rounded,
                          "Nhà xe",
                          _summary["operators"]!,
                          Colors.green,
                        ),
                        _buildStatCard(
                          context,
                          Icons.alt_route_rounded,
                          "Tuyến xe",
                          _summary["routes"]!,
                          Colors.orange,
                        ),
                        _buildStatCard(
                          context,
                          Icons.receipt_long_rounded,
                          "Vé đã bán",
                          _summary["bookings"]!,
                          Colors.purple,
                        ),
                      ],
                    ),

                    const SizedBox(height: 28),

                    Text(
                      "Doanh thu theo tháng (triệu VNĐ)",
                      style: context.textStyle16.copyWith(
                        fontWeight: FontWeight.w700,
                        color: Colors.grey[800],
                      ),
                    ),
                    const SizedBox(height: 12),

                    // --- Chart Card ---
                    AppCard(
                      padding: const EdgeInsets.all(16),
                      child: AspectRatio(
                        aspectRatio: 1.7,
                        child: BarChart(
                          BarChartData(
                            alignment: BarChartAlignment.spaceAround,
                            borderData: FlBorderData(show: false),
                            titlesData: FlTitlesData(
                              bottomTitles: AxisTitles(
                                sideTitles: SideTitles(
                                  showTitles: true,
                                  getTitlesWidget: (value, _) {
                                    final index = value.toInt();
                                    if (index >= _revenueData.length) {
                                      return const SizedBox.shrink();
                                    }
                                    return Padding(
                                      padding: const EdgeInsets.only(top: 4),
                                      child: Text(
                                        _revenueData[index]["month"]!
                                            .toString(),
                                        style: context.textStyle12.copyWith(
                                          color: Colors.grey[700],
                                        ),
                                      ),
                                    );
                                  },
                                ),
                              ),
                              leftTitles: AxisTitles(
                                sideTitles: SideTitles(showTitles: false),
                              ),
                              rightTitles: AxisTitles(
                                sideTitles: SideTitles(showTitles: false),
                              ),
                              topTitles: AxisTitles(
                                sideTitles: SideTitles(showTitles: false),
                              ),
                            ),
                            gridData: FlGridData(show: false),
                            barGroups: List.generate(_revenueData.length, (
                              index,
                            ) {
                              final value = double.parse(
                                _revenueData[index]["value"]!.toString(),
                              );
                              return BarChartGroupData(
                                x: index,
                                barRods: [
                                  BarChartRodData(
                                    toY: value,
                                    color: colorScheme.primary,
                                    width: 12,
                                    borderRadius: BorderRadius.circular(4),
                                  ),
                                ],
                              );
                            }),
                          ),
                        ),
                      ),
                    ),

                    const SizedBox(height: 28),

                    // --- Footer ---
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        Text(
                          "Tổng doanh thu năm 2025:",
                          style: context.textStyle14.copyWith(
                            fontWeight: FontWeight.w600,
                          ),
                        ),
                        Text(
                          "${currency.format(614000000)} VNĐ",
                          style: context.textStyle14.copyWith(
                            color: colorScheme.primary,
                            fontWeight: FontWeight.bold,
                          ),
                        ),
                      ],
                    ),
                    const SizedBox(height: 16),
                    Center(
                      child: AppButton(
                        label: "Xem báo cáo chi tiết",
                        type: AppButtonType.primary,
                        onPressed: () {
                          // TODO: navigate to reports
                        },
                      ),
                    ),
                  ],
                ),
              ),
            ),
    );
  }

  Widget _buildStatCard(
    BuildContext context,
    IconData icon,
    String title,
    int value,
    Color color,
  ) {
    return AppCard(
      padding: const EdgeInsets.all(16),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(icon, color: color, size: 28),
          const SizedBox(height: 8),
          Text(
            NumberFormat('#,###').format(value),
            style: context.textStyle20.copyWith(
              fontWeight: FontWeight.bold,
              color: color,
            ),
          ),
          const SizedBox(height: 4),
          Text(
            title,
            style: context.textStyle14.copyWith(color: Colors.grey[700]),
          ),
        ],
      ),
    );
  }
}
