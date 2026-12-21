class OperatorTripDetail {
  final Map<String, dynamic> trip;
  final Map<String, dynamic> operator;

  /// Alias for screens that previously relied on a `raw` field.
  /// In this detail response, the primary payload is `trip`.
  Map<String, dynamic> get raw => trip;

  /// Alias for screens that used `operatorData`.
  Map<String, dynamic> get operatorData => operator;

  const OperatorTripDetail({
    required this.trip,
    required this.operator,
  });

  factory OperatorTripDetail.fromJson(Map<String, dynamic> json) {
    return OperatorTripDetail(
      trip: (json['trip'] as Map<String, dynamic>?) ?? const <String, dynamic>{},
      operator:
      (json['operator'] as Map<String, dynamic>?) ?? const <String, dynamic>{},
    );
  }
}
