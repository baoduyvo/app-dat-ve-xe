class OperatorTrip {
  final String? uuid;
  final int? id;
  final String? tripCode;
  final DateTime? departureTime;
  final DateTime? arrivalTime;

  // dữ liệu hiển thị
  final num? price;
  final int? totalSeats;
  final String? status;

  // ✅ CHỈ DÙNG published
  final bool? published;

  // giữ raw để debug
  final Map<String, dynamic>? raw;

  const OperatorTrip({
    this.uuid,
    this.id,
    this.tripCode,
    this.departureTime,
    this.arrivalTime,
    this.price,
    this.totalSeats,
    this.status,
    this.published,
    this.raw,
  });

  factory OperatorTrip.fromJson(Map<String, dynamic> json) {
    DateTime? _parseDate(dynamic v) {
      if (v == null) return null;
      try {
        return DateTime.parse(v.toString());
      } catch (_) {
        return null;
      }
    }

    bool? _parseBoolNullable(dynamic v) {
      if (v == null) return null;
      if (v is bool) return v;
      if (v is num) return v != 0;
      final s = v.toString().trim().toLowerCase();
      if (s == 'true' || s == '1' || s == 'yes') return true;
      if (s == 'false' || s == '0' || s == 'no') return false;
      return null;
    }

    return OperatorTrip(
      uuid: json['uuid']?.toString(),
      id: (json['id'] as num?)?.toInt(),
      tripCode: json['tripCode']?.toString(),
      departureTime: _parseDate(json['departureTime']),
      arrivalTime: _parseDate(json['arrivalTime']),
      // backend của bạn trả basePrice
      price: (json['basePrice'] ?? json['price']) as num?,
      totalSeats: (json['totalSeats'] as num?)?.toInt(),
      status: json['status']?.toString(),
      published: _parseBoolNullable(json['published']),
      raw: json,
    );
  }
}
