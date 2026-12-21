import '../operator_info.dart';
import '../operator_vehicle.dart';

class OperatorVehiclesResponse {
  final OperatorInfo? operatorInfo;
  final List<OperatorVehicle> vehicles;

  const OperatorVehiclesResponse({this.operatorInfo, this.vehicles = const []});

  factory OperatorVehiclesResponse.fromJson(Map<String, dynamic> json) {
    final operatorJson =
    (json['operator'] is Map<String, dynamic>) ? json['operator'] as Map<String, dynamic> : null;
    final vehiclesJson = (json['vehicles'] is List) ? json['vehicles'] as List : const [];

    return OperatorVehiclesResponse(
      operatorInfo: operatorJson == null ? null : OperatorInfo.fromJson(operatorJson),
      vehicles: vehiclesJson
          .whereType<Map>()
          .map((e) => OperatorVehicle.fromJson(Map<String, dynamic>.from(e)))
          .toList(),
    );
  }
}
