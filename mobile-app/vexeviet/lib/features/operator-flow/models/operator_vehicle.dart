class OperatorVehicle {
  final String? uuid;
  final int? id;
  final String? plateNumber;
  final String? vehicleType;
  final String? brand;
  final String? model;
  final int? manufactureYear;
  final int? totalSeats;
  final int? floorCount;
  final Map<String, dynamic>? amenities;
  final bool? active;

  final Map<String, dynamic>? raw;

  const OperatorVehicle({
    this.uuid,
    this.id,
    this.plateNumber,
    this.vehicleType,
    this.brand,
    this.model,
    this.manufactureYear,
    this.totalSeats,
    this.floorCount,
    this.amenities,
    this.active,
    this.raw,
  });

  factory OperatorVehicle.fromJson(Map<String, dynamic> json) {
    Map<String, dynamic>? amenities;
    final am = json['amenities'];
    if (am is Map) {
      amenities = Map<String, dynamic>.from(am);
    }

    return OperatorVehicle(
      uuid: json['uuid']?.toString(),
      id: (json['id'] as num?)?.toInt(),
      plateNumber: json['plateNumber']?.toString(),
      vehicleType: json['vehicleType']?.toString(),
      brand: json['brand']?.toString(),
      model: json['model']?.toString(),
      manufactureYear: (json['manufactureYear'] as num?)?.toInt(),
      totalSeats: (json['totalSeats'] as num?)?.toInt(),
      floorCount: (json['floorCount'] as num?)?.toInt(),
      amenities: amenities,
      active: json['active'] is bool ? json['active'] as bool : null,
      raw: json,
    );
  }
}
