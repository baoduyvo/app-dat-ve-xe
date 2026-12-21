import '../operator_route.dart';
import 'paginated_data.dart';

class OperatorRoutesResponse {
  final PaginatedData? pageable;
  final List<OperatorRoute> routes;

  const OperatorRoutesResponse({this.pageable, this.routes = const []});

  factory OperatorRoutesResponse.fromJson(Map<String, dynamic> json) {
    final pageableJson =
    (json['pageableData'] is Map<String, dynamic>) ? json['pageableData'] as Map<String, dynamic> : null;
    final dataJson = (json['data'] is List) ? json['data'] as List : const [];

    return OperatorRoutesResponse(
      pageable: pageableJson == null ? null : PaginatedData.fromJson(pageableJson),
      routes: dataJson
          .whereType<Map>()
          .map((e) => OperatorRoute.fromJson(Map<String, dynamic>.from(e)))
          .toList(),
    );
  }
}
