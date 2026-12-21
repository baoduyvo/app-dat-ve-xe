class OperatorVehicleSeat {
  final String code;   // ví dụ "1A"
  final String status; // available / booked / ...

  const OperatorVehicleSeat({
    required this.code,
    required this.status,
  });

  factory OperatorVehicleSeat.fromJson(dynamic json) {
    // Backend có thể trả:
    // - List<String>: ["1A","1B"]
    // - List<Map>: [{"code":"1A","status":"available"}] hoặc {"seatNumber":"1A",...}
    if (json is String) {
      return OperatorVehicleSeat(code: json, status: 'available');
    }
    if (json is Map<String, dynamic>) {
      final code = (json['code'] ??
          json['seatCode'] ??
          json['seatNumber'] ??
          json['name'] ??
          '')
          .toString();
      final status = (json['status'] ?? json['state'] ?? 'available').toString();
      return OperatorVehicleSeat(code: code, status: status);
    }
    return const OperatorVehicleSeat(code: '', status: 'available');
  }
}
