import '../operator_booking.dart';

class OperatorBookingsPageResponse {
  final List<OperatorBooking> content;
  final int pageNumber;
  final int pageSize;
  final int totalPages;
  final int totalElements;
  final bool last;

  const OperatorBookingsPageResponse({
    required this.content,
    required this.pageNumber,
    required this.pageSize,
    required this.totalPages,
    required this.totalElements,
    required this.last,
  });

  factory OperatorBookingsPageResponse.fromJson(Map<String, dynamic> json) {
    if (json['data'] is List) {
      final list = (json['data'] as List)
          .whereType<Map>()
          .map((e) => OperatorBooking.fromJson(Map<String, dynamic>.from(e)))
          .toList();

      final p = json['pagination'];
      final pageNumber = (p is Map ? (p['pageNumber'] as num?)?.toInt() : null) ?? 1;
      final pageSize = (p is Map ? (p['pageSize'] as num?)?.toInt() : null) ?? 10;
      final totalPages = (p is Map ? (p['totalPage'] as num?)?.toInt() : null) ?? 0;
      final totalElements =
          (p is Map ? (p['totalRecord'] as num?)?.toInt() : null) ?? 0;

      final bool last = totalPages <= 0 ? true : pageNumber >= totalPages;

      return OperatorBookingsPageResponse(
        content: list,
        pageNumber: pageNumber,
        pageSize: pageSize,
        totalPages: totalPages,
        totalElements: totalElements,
        last: last,
      );
    }

    final rawContent = json['content'];
    final list = rawContent is List ? rawContent : <dynamic>[];

    return OperatorBookingsPageResponse(
      content: list
          .whereType<Map>()
          .map((e) => OperatorBooking.fromJson(Map<String, dynamic>.from(e)))
          .toList(),
      pageNumber: ((json['number'] as num?)?.toInt() ?? 0) + 1,
      pageSize: (json['size'] as num?)?.toInt() ?? 10,
      totalPages: (json['totalPages'] as num?)?.toInt() ?? 0,
      totalElements: (json['totalElements'] as num?)?.toInt() ?? 0,
      last: (json['last'] == true),
    );
  }
}
