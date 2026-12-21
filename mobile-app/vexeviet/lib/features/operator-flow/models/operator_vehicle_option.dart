class OperatorVehicleOption {
  final int id;
  final String code;
  final String name;
  final int totalSeats;
  final int floorCount;

  const OperatorVehicleOption({
    required this.id,
    required this.code,
    required this.name,
    required this.totalSeats,
    required this.floorCount,
  });

  factory OperatorVehicleOption.fromJson(Map<String, dynamic> json) {
    return OperatorVehicleOption(
      id: (json['id'] as num?)?.toInt() ?? 0,
      code: (json['code'] ?? '').toString(),
      name: (json['name'] ?? '').toString(),
      totalSeats: (json['totalSeats'] as num?)?.toInt() ?? 0,
      floorCount: (json['floorCount'] as num?)?.toInt() ?? 0,
    );
  }
}
