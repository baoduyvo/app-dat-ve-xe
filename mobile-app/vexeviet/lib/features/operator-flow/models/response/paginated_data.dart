class PaginatedData {
  final int? pageNumber;
  final int? pageSize;
  final int? totalPage;
  final int? totalRecord;

  const PaginatedData({
    this.pageNumber,
    this.pageSize,
    this.totalPage,
    this.totalRecord,
  });

  factory PaginatedData.fromJson(Map<String, dynamic> json) {
    return PaginatedData(
      pageNumber: (json['pageNumber'] as num?)?.toInt(),
      pageSize: (json['pageSize'] as num?)?.toInt(),
      totalPage: (json['totalPage'] as num?)?.toInt(),
      totalRecord: (json['totalRecord'] as num?)?.toInt(),
    );
  }
}
