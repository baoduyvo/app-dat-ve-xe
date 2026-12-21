class OperatorTripPayload {
  final String tripCode;
  final String departureTime; // ISO string
  final String arrivalTime; // ISO string
  final int basePrice;
  final int totalSeats;
  final int availableSeats;
  final String status; // SCHEDULED / COMPLETED...
  final bool published;
  final int? vehicleId;
  final int? routeId;

  const OperatorTripPayload({
    required this.tripCode,
    required this.departureTime,
    required this.arrivalTime,
    required this.basePrice,
    required this.totalSeats,
    required this.availableSeats,
    required this.status,
    required this.published,
    this.vehicleId,
    this.routeId,
  });

  Map<String, dynamic> toJson() => {
    "tripCode": tripCode,
    "departureTime": departureTime,
    "arrivalTime": arrivalTime,
    "basePrice": basePrice,
    "totalSeats": totalSeats,
    "availableSeats": availableSeats,
    "status": status,
    "published": published,
    if (vehicleId != null) "vehicleId": vehicleId,
    if (routeId != null) "routeId": routeId,
  };
}
