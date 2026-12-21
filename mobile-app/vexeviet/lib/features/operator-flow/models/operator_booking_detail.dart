class OperatorBookingDetail {
  final int? id;
  final String? bookingCode;

  final String? passengerName;
  final String? passengerPhone;
  final String? passengerEmail;

  final int? tripId;
  final String? routeName;
  final String? departureLocation;
  final String? arrivalLocation;
  final DateTime? departureTime;
  final DateTime? arrivalTime;

  final String? vehicleType;
  final String? licensePlate;

  final int? totalSeats;
  final List<String>? seatNumbers;
  final num? subtotal;
  final num? discountAmount;
  final num? totalPrice;

  final String? status;
  final String? paymentStatus;

  final String? pickupPointName;
  final String? pickupPointAddress;
  final String? dropoffPointName;
  final String? dropoffPointAddress;

  final DateTime? reservedAt;
  final DateTime? confirmedAt;
  final DateTime? cancelledAt;
  final DateTime? expiresAt;

  final String? notes;

  final List<PaymentInfo>? payments;
  final RefundInfo? refund;

  final Map<String, dynamic>? raw;

  const OperatorBookingDetail({
    this.id,
    this.bookingCode,
    this.passengerName,
    this.passengerPhone,
    this.passengerEmail,
    this.tripId,
    this.routeName,
    this.departureLocation,
    this.arrivalLocation,
    this.departureTime,
    this.arrivalTime,
    this.vehicleType,
    this.licensePlate,
    this.totalSeats,
    this.seatNumbers,
    this.subtotal,
    this.discountAmount,
    this.totalPrice,
    this.status,
    this.paymentStatus,
    this.pickupPointName,
    this.pickupPointAddress,
    this.dropoffPointName,
    this.dropoffPointAddress,
    this.reservedAt,
    this.confirmedAt,
    this.cancelledAt,
    this.expiresAt,
    this.notes,
    this.payments,
    this.refund,
    this.raw,
  });

  static DateTime? _parseDate(dynamic v) {
    if (v == null) return null;
    if (v is DateTime) return v;
    try {
      return DateTime.parse(v.toString());
    } catch (_) {
      return null;
    }
  }

  static num? _parseNum(dynamic v) {
    if (v == null) return null;
    if (v is num) return v;
    return num.tryParse(v.toString());
  }

  factory OperatorBookingDetail.fromJson(Map<String, dynamic> json) {
    final seats = json['seatNumbers'];
    List<String>? seatList;
    if (seats is List) {
      seatList = seats.map((e) => e.toString()).toList();
    }

    final pays = json['payments'];
    List<PaymentInfo>? payList;
    if (pays is List) {
      payList = pays
          .whereType<Map>()
          .map((e) => PaymentInfo.fromJson(Map<String, dynamic>.from(e)))
          .toList();
    }

    final ref = json['refund'];
    RefundInfo? refund;
    if (ref is Map) {
      refund = RefundInfo.fromJson(Map<String, dynamic>.from(ref));
    }

    return OperatorBookingDetail(
      id: (json['id'] as num?)?.toInt(),
      bookingCode: json['bookingCode']?.toString(),
      passengerName: json['passengerName']?.toString(),
      passengerPhone: json['passengerPhone']?.toString(),
      passengerEmail: json['passengerEmail']?.toString(),
      tripId: (json['tripId'] as num?)?.toInt(),
      routeName: json['routeName']?.toString(),
      departureLocation: json['departureLocation']?.toString(),
      arrivalLocation: json['arrivalLocation']?.toString(),
      departureTime: _parseDate(json['departureTime']),
      arrivalTime: _parseDate(json['arrivalTime']),
      vehicleType: json['vehicleType']?.toString(),
      licensePlate: json['licensePlate']?.toString(),
      totalSeats: (json['totalSeats'] as num?)?.toInt(),
      seatNumbers: seatList,
      subtotal: _parseNum(json['subtotal']),
      discountAmount: _parseNum(json['discountAmount']),
      totalPrice: _parseNum(json['totalPrice']),
      status: json['status']?.toString(),
      paymentStatus: json['paymentStatus']?.toString(),
      pickupPointName: json['pickupPointName']?.toString(),
      pickupPointAddress: json['pickupPointAddress']?.toString(),
      dropoffPointName: json['dropoffPointName']?.toString(),
      dropoffPointAddress: json['dropoffPointAddress']?.toString(),
      reservedAt: _parseDate(json['reservedAt']),
      confirmedAt: _parseDate(json['confirmedAt']),
      cancelledAt: _parseDate(json['cancelledAt']),
      expiresAt: _parseDate(json['expiresAt']),
      notes: json['notes']?.toString(),
      payments: payList,
      refund: refund,
      raw: json,
    );
  }
}

class PaymentInfo {
  final int? id;
  final String? transactionId;
  final num? amount;
  final String? status;
  final String? paymentMethod;
  final DateTime? paidAt;

  const PaymentInfo({
    this.id,
    this.transactionId,
    this.amount,
    this.status,
    this.paymentMethod,
    this.paidAt,
  });

  static DateTime? _parseDate(dynamic v) {
    if (v == null) return null;
    if (v is DateTime) return v;
    try {
      return DateTime.parse(v.toString());
    } catch (_) {
      return null;
    }
  }

  static num? _parseNum(dynamic v) {
    if (v == null) return null;
    if (v is num) return v;
    return num.tryParse(v.toString());
  }

  factory PaymentInfo.fromJson(Map<String, dynamic> json) {
    return PaymentInfo(
      id: (json['id'] as num?)?.toInt(),
      transactionId: json['transactionId']?.toString(),
      amount: _parseNum(json['amount']),
      status: json['status']?.toString(),
      paymentMethod: json['paymentMethod']?.toString(),
      paidAt: _parseDate(json['paidAt']),
    );
  }
}

class RefundInfo {
  final int? id;
  final num? requestedAmount;
  final num? approvedAmount;
  final num? cancellationFee;
  final String? status;
  final String? reason;
  final DateTime? requestedAt;
  final DateTime? completedAt;

  const RefundInfo({
    this.id,
    this.requestedAmount,
    this.approvedAmount,
    this.cancellationFee,
    this.status,
    this.reason,
    this.requestedAt,
    this.completedAt,
  });

  static DateTime? _parseDate(dynamic v) {
    if (v == null) return null;
    if (v is DateTime) return v;
    try {
      return DateTime.parse(v.toString());
    } catch (_) {
      return null;
    }
  }

  static num? _parseNum(dynamic v) {
    if (v == null) return null;
    if (v is num) return v;
    return num.tryParse(v.toString());
  }

  factory RefundInfo.fromJson(Map<String, dynamic> json) {
    return RefundInfo(
      id: (json['id'] as num?)?.toInt(),
      requestedAmount: _parseNum(json['requestedAmount']),
      approvedAmount: _parseNum(json['approvedAmount']),
      cancellationFee: _parseNum(json['cancellationFee']),
      status: json['status']?.toString(),
      reason: json['reason']?.toString(),
      requestedAt: _parseDate(json['requestedAt']),
      completedAt: _parseDate(json['completedAt']),
    );
  }
}
