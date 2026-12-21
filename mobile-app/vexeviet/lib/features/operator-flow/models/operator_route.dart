class OperatorRoute {
  final String? uuid;
  final int? id;
  final String? name;

  final String? fromProvince;
  final String? fromCity;
  final String? toProvince;
  final String? toCity;

  final num? distanceKm;
  final int? estimatedDurationMinutes;
  final bool? isPopular;
  final bool? isActive;

  final Map<String, dynamic>? raw;

  const OperatorRoute({
    this.uuid,
    this.id,
    this.name,
    this.fromProvince,
    this.fromCity,
    this.toProvince,
    this.toCity,
    this.distanceKm,
    this.estimatedDurationMinutes,
    this.isPopular,
    this.isActive,
    this.raw,
  });

  factory OperatorRoute.fromJson(Map<String, dynamic> json) {
    // API routes trả dạng list item: { "route": { ... } }
    final routeJson = (json['route'] is Map<String, dynamic>)
        ? (json['route'] as Map<String, dynamic>)
        : json;

    return OperatorRoute(
      uuid: routeJson['uuid']?.toString(),
      id: (routeJson['id'] as num?)?.toInt(),
      name: routeJson['name']?.toString(),
      fromProvince: routeJson['fromProvince']?.toString(),
      fromCity: routeJson['fromCity']?.toString(),
      toProvince: routeJson['toProvince']?.toString(),
      toCity: routeJson['toCity']?.toString(),
      distanceKm: routeJson['distanceKm'] as num?,
      estimatedDurationMinutes:
      (routeJson['estimatedDurationMinutes'] as num?)?.toInt(),
      isPopular: routeJson['isPopular'] as bool?,
      isActive: routeJson['isActive'] as bool?,
      raw: routeJson,
    );
  }

  String get displayName {
    String join2(String? a, String? b) {
      final parts = [a, b].where((e) => (e ?? '').trim().isNotEmpty).toList();
      return parts.join(', ');
    }

    final from = join2(fromCity, fromProvince);
    final to = join2(toCity, toProvince);

    if (from.isEmpty && to.isEmpty) return name ?? '---';
    return '${from.isEmpty ? '---' : from} → ${to.isEmpty ? '---' : to}';
  }

  String? get title => null;
}
