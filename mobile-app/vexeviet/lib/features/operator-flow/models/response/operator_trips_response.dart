import '../operator_info.dart';
import '../operator_trip.dart';

class OperatorTripsResponse {
  final OperatorInfo? operatorInfo;
  final List<OperatorTrip> trips;

  const OperatorTripsResponse({this.operatorInfo, this.trips = const []});

  factory OperatorTripsResponse.fromJson(Map<String, dynamic> json) {
    final operatorJson =
    (json['operator'] is Map<String, dynamic>) ? json['operator'] as Map<String, dynamic> : null;
    final tripsJson = (json['trips'] is List) ? json['trips'] as List : const [];

    return OperatorTripsResponse(
      operatorInfo: operatorJson == null ? null : OperatorInfo.fromJson(operatorJson),
      trips: tripsJson
          .whereType<Map>()
          .map((e) => OperatorTrip.fromJson(Map<String, dynamic>.from(e)))
          .toList(),
    );
  }
}
