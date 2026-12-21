import 'package:json_annotation/json_annotation.dart';

part 'popular_trip_response.g.dart';

@JsonSerializable()
class PopularTripResponse {
  final int routeId;
  final String fromProvince;
  final String toProvince;
  final String routeName;
  final double minPrice;
  final double maxPrice;
  final int totalTrips;
  final int totalBookings;
  final String? operatorLogoUrl;
  final String? operatorName;

  const PopularTripResponse({
    required this.routeId,
    required this.fromProvince,
    required this.toProvince,
    required this.routeName,
    required this.minPrice,
    required this.maxPrice,
    required this.totalTrips,
    required this.totalBookings,
    this.operatorLogoUrl,
    this.operatorName,
  });

  factory PopularTripResponse.fromJson(Map<String, dynamic> json) =>
      _$PopularTripResponseFromJson(json);

  Map<String, dynamic> toJson() => _$PopularTripResponseToJson(this);

  String get routeDisplay => '$fromProvince → $toProvince';

  String get priceDisplay {
    if (minPrice == maxPrice) {
      return '${minPrice.toInt()}đ';
    }
    return '${minPrice.toInt()}đ - ${maxPrice.toInt()}đ';
  }

  String get priceRangeDisplay => 'Giá chỉ từ ${minPrice.toInt()}đ';
}