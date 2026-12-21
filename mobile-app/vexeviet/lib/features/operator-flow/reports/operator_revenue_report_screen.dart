import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:fl_chart/fl_chart.dart';
import 'package:vexeviet/common/extensions/text_style_ext.dart';

class OperatorRevenueReportScreen extends StatefulWidget {
  const OperatorRevenueReportScreen({super.key});

  @override
  State<OperatorRevenueReportScreen> createState() =>
      _OperatorRevenueReportScreenState();
}

class _OperatorRevenueReportScreenState
    extends State<OperatorRevenueReportScreen> {
  String _selectedMonth = DateFormat(
    'MMMM yyyy',
    'vi_VN',
  ).format(DateTime.now());

  final Map<String, dynamic> _reportData = {
    'totalRevenue': 184000000,
    'totalTrips': 52,
    'totalTickets': 1124,
    'averageRevenue': 3538461,
  };

  final List<double> _dailyRevenue = [
    5,
    8,
    3,
    9,
    7,
    12,
    10,
    11,
    6,
    4,
    9,
    13,
    7,
    10,
    6,
    12,
    11,
    8,
    9,
    5,
    10,
    7,
    13,
    9,
    8,
    11,
    6,
    10,
    9,
    12,
  ];

  void _onSelectMonth() async {
    final now = DateTime.now();
    final DateTime? picked = await showDatePicker(
      context: context,
      initialDate: now,
      firstDate: DateTime(2023, 1),
      lastDate: DateTime(now.year + 1),
      locale: const Locale('vi', 'VN'),
      initialDatePickerMode: DatePickerMode.year,
    );

    if (picked != null) {
      setState(() {
        _selectedMonth = DateFormat('MMMM yyyy', 'vi_VN').format(picked);
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;
    final currencyFormat = NumberFormat('#,###');

    return Scaffold(
      backgroundColor: colorScheme.surface,
      appBar: AppBar(
        title: Text(
          "Báo cáo doanh thu",
          style: context.textStyle18.copyWith(fontWeight: FontWeight.w700),
        ),
        centerTitle: true,
        backgroundColor: colorScheme.surface,
        elevation: 0,
      ),
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              // --- Month Filter ---
              GestureDetector(
                onTap: _onSelectMonth,
                child: Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 16,
                    vertical: 14,
                  ),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(14),
                    boxShadow: [
                      BoxShadow(
                        color: Colors.black.withValues(alpha: 0.05),
                        blurRadius: 6,
                        offset: const Offset(0, 3),
                      ),
                    ],
                  ),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Text(
                        _selectedMonth,
                        style: context.textStyle16.copyWith(
                          fontWeight: FontWeight.w600,
                        ),
                      ),
                      const Icon(
                        Icons.calendar_today_rounded,
                        size: 20,
                        color: Colors.blueAccent,
                      ),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 24),

              // --- Summary Cards ---
              GridView.count(
                crossAxisCount: 2,
                crossAxisSpacing: 12,
                mainAxisSpacing: 12,
                childAspectRatio: 1.4,
                shrinkWrap: true,
                physics: const NeverScrollableScrollPhysics(),
                children: [
                  _buildSummaryCard(
                    context,
                    "Tổng doanh thu",
                    "${currencyFormat.format(_reportData['totalRevenue'])}đ",
                    Icons.attach_money_rounded,
                    Colors.green,
                  ),
                  _buildSummaryCard(
                    context,
                    "Tổng chuyến",
                    "${_reportData['totalTrips']}",
                    Icons.directions_bus_rounded,
                    Colors.blueAccent,
                  ),
                  _buildSummaryCard(
                    context,
                    "Tổng vé",
                    "${_reportData['totalTickets']}",
                    Icons.confirmation_num_rounded,
                    Colors.orangeAccent,
                  ),
                  _buildSummaryCard(
                    context,
                    "Doanh thu TB",
                    "${currencyFormat.format(_reportData['averageRevenue'])}đ",
                    Icons.trending_up_rounded,
                    Colors.purpleAccent,
                  ),
                ],
              ),

              const SizedBox(height: 28),

              Text(
                "Doanh thu theo ngày trong tháng",
                style: context.textStyle16.copyWith(
                  fontWeight: FontWeight.w700,
                ),
              ),
              const SizedBox(height: 12),

              // --- Chart Container ---
              Container(
                height: 220,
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
                child: BarChart(
                  BarChartData(
                    gridData: FlGridData(show: false),
                    borderData: FlBorderData(show: false),
                    titlesData: FlTitlesData(
                      bottomTitles: AxisTitles(
                        sideTitles: SideTitles(
                          showTitles: true,
                          reservedSize: 22,
                          getTitlesWidget: (value, _) {
                            final day = value.toInt() + 1;
                            return Text(
                              day.toString(),
                              style: context.textStyle10.copyWith(
                                color: Colors.grey[700],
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
                    barGroups: _dailyRevenue.asMap().entries.map((entry) {
                      final index = entry.key;
                      final revenue = entry.value;
                      return BarChartGroupData(
                        x: index,
                        barRods: [
                          BarChartRodData(
                            toY: revenue,
                            color: colorScheme.primary,
                            borderRadius: BorderRadius.circular(6),
                          ),
                        ],
                      );
                    }).toList(),
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildSummaryCard(
    BuildContext context,
    String title,
    String value,
    IconData icon,
    Color color,
  ) {
    return Container(
      padding: const EdgeInsets.all(16),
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
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(icon, color: color, size: 30),
          const SizedBox(height: 8),
          Text(
            title,
            textAlign: TextAlign.center,
            style: context.textStyle14.copyWith(color: Colors.grey[700]),
          ),
          const SizedBox(height: 4),
          Text(
            value,
            textAlign: TextAlign.center,
            style: context.textStyle18.copyWith(
              fontWeight: FontWeight.w700,
              color: color,
            ),
          ),
        ],
      ),
    );
  }
}
