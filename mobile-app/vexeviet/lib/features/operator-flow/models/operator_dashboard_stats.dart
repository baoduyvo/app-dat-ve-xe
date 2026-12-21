class OperatorDashboardStats {
  final String? startDate;
  final num? totalRevenue;
  final int? totalTripsToday;
  final int? totalTicketsBookedToday;
  final int? activeVehicles;

  const OperatorDashboardStats({
    this.startDate,
    this.totalRevenue,
    this.totalTripsToday,
    this.totalTicketsBookedToday,
    this.activeVehicles,
  });

  factory OperatorDashboardStats.fromJson(Map<String, dynamic> json) {
    return OperatorDashboardStats(
      startDate: json['startDate']?.toString(),
      totalRevenue: json['totalRevenue'] as num?,
      totalTripsToday: (json['totalTripsToday'] as num?)?.toInt(),
      totalTicketsBookedToday: (json['totalTicketsBookedToday'] as num?)?.toInt(),
      activeVehicles: (json['activeVehicles'] as num?)?.toInt(),
    );
  }
}
