class OperatorVehiclePayload {
  final String plateNumber;
  final String vehicleType;
  final String brand;
  final String model;
  final int manufactureYear;
  final int totalSeats;
  final int floorCount;
  final Map<String, bool> amenities;
  final Map<String, String> seatMapConfig;
  final bool active;

  /// Only required for CREATE (POST /vehicles).
  final int? optionId;

  const OperatorVehiclePayload({
    required this.plateNumber,
    required this.vehicleType,
    required this.brand,
    required this.model,
    required this.manufactureYear,
    required this.totalSeats,
    required this.floorCount,
    required this.amenities,
    required this.seatMapConfig,
    required this.active,
    this.optionId,
  });

  /// Create JSON body.
  /// - swagger POST example uses: plateNumber, vehicleType, brand, model, manufactureYear, amenities, seatMapConfig, active, optionId
  Map<String, dynamic> toJson({bool includeOptionId = false}) {
    final map = <String, dynamic>{
      'plateNumber': plateNumber,
      'vehicleType': vehicleType,
      'brand': brand,
      'model': model,
      'manufactureYear': manufactureYear,
      'amenities': amenities,
      'seatMapConfig': seatMapConfig,
      'active': active,
      // For PUT, backend may accept totalSeats/floorCount; for POST it can ignore or override based on optionId.
      'totalSeats': totalSeats,
      'floorCount': floorCount,
    };

    if (includeOptionId && optionId != null) {
      map['optionId'] = optionId;
    }
    return map;
  }

  OperatorVehiclePayload copyWith({
    String? plateNumber,
    String? vehicleType,
    String? brand,
    String? model,
    int? manufactureYear,
    int? totalSeats,
    int? floorCount,
    Map<String, bool>? amenities,
    Map<String, String>? seatMapConfig,
    bool? active,
    int? optionId,
  }) {
    return OperatorVehiclePayload(
      plateNumber: plateNumber ?? this.plateNumber,
      vehicleType: vehicleType ?? this.vehicleType,
      brand: brand ?? this.brand,
      model: model ?? this.model,
      manufactureYear: manufactureYear ?? this.manufactureYear,
      totalSeats: totalSeats ?? this.totalSeats,
      floorCount: floorCount ?? this.floorCount,
      amenities: amenities ?? this.amenities,
      seatMapConfig: seatMapConfig ?? this.seatMapConfig,
      active: active ?? this.active,
      optionId: optionId ?? this.optionId,
    );
  }
}
