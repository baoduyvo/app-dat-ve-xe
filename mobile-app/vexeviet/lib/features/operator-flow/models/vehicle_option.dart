class VehicleOption {
  final int id;
  final String code;
  final String name;
  final int totalSeats;
  final int floorCount;

  const VehicleOption({
    required this.id,
    required this.code,
    required this.name,
    required this.totalSeats,
    required this.floorCount,
  });

  factory VehicleOption.fromJson(Map<String, dynamic> json) {
    return VehicleOption(
      id: (json['id'] as num?)?.toInt() ?? 0,
      code: (json['code'] ?? '').toString(),
      name: (json['name'] ?? '').toString(),
      totalSeats: (json['totalSeats'] as num?)?.toInt() ?? 0,
      floorCount: (json['floorCount'] as num?)?.toInt() ?? 0,
    );
  }

  Map<String, dynamic> toJson() => {
    'id': id,
    'code': code,
    'name': name,
    'totalSeats': totalSeats,
    'floorCount': floorCount,
  };
}
