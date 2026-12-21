class OperatorVehicleDetail {
  final int? id;
  final String? uuid;
  final String? plateNumber;
  final String? vehicleType;
  final String? brand;
  final String? model;
  final int? manufactureYear;
  final int? totalSeats;
  final int? floorCount;
  final Map<String, dynamic>? amenities;
  final Map<String, dynamic>? seatMapConfig;
  final bool? active;

  /// keep full raw response if needed
  final Map<String, dynamic>? raw;

  const OperatorVehicleDetail({
    this.id,
    this.uuid,
    this.plateNumber,
    this.vehicleType,
    this.brand,
    this.model,
    this.manufactureYear,
    this.totalSeats,
    this.floorCount,
    this.amenities,
    this.seatMapConfig,
    this.active,
    this.raw,
  });

  factory OperatorVehicleDetail.fromJson(Map<String, dynamic> json) {
    final vehicle = (json['vehicle'] is Map<String, dynamic>)
        ? (json['vehicle'] as Map<String, dynamic>)
        : (json['data'] is Map<String, dynamic>)
        ? (json['data'] as Map<String, dynamic>)
        : json;

    return OperatorVehicleDetail(
      id: (vehicle['id'] as num?)?.toInt(),
      uuid: vehicle['uuid']?.toString(),
      plateNumber: vehicle['plateNumber']?.toString(),
      vehicleType: vehicle['vehicleType']?.toString(),
      brand: vehicle['brand']?.toString(),
      model: vehicle['model']?.toString(),
      manufactureYear: (vehicle['manufactureYear'] as num?)?.toInt(),
      totalSeats: (vehicle['totalSeats'] as num?)?.toInt(),
      floorCount: (vehicle['floorCount'] as num?)?.toInt(),
      amenities: (vehicle['amenities'] is Map<String, dynamic>)
          ? (vehicle['amenities'] as Map<String, dynamic>)
          : null,
      seatMapConfig: (vehicle['seatMapConfig'] is Map<String, dynamic>)
          ? (vehicle['seatMapConfig'] as Map<String, dynamic>)
          : null,
      active: vehicle['active'] as bool?,
      raw: json,
    );
  }
}
