import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/booking_status.dart';

part 'my_booking_filter_request.g.dart';

@JsonSerializable()
class MyBookingFilterRequest extends Equatable {
  final BookingStatus? status;
  final String? paymentStatus; // "PAID", "PENDING", "FAILED"
  final String? fromDate; // Format: yyyy-MM-dd
  final String? toDate; // Format: yyyy-MM-dd
  final String? fromProvince;
  final String? toProvince;
  final int? operatorId;
  final String? keyword;
  final double? minPrice;
  final double? maxPrice;

  const MyBookingFilterRequest({
    this.status,
    this.paymentStatus,
    this.fromDate,
    this.toDate,
    this.fromProvince,
    this.toProvince,
    this.operatorId,
    this.keyword,
    this.minPrice,
    this.maxPrice,
  });

  factory MyBookingFilterRequest.fromJson(Map<String, dynamic> json) =>
      _$MyBookingFilterRequestFromJson(json);

  Map<String, dynamic> toJson() {
    final json = _$MyBookingFilterRequestToJson(this);
    
    // Convert BookingStatus enum to uppercase string
    if (status != null) {
      json['status'] = status!.name.toUpperCase();
    }
    
    // Remove null values
    json.removeWhere((key, value) => value == null);
    
    return json;
  }

  // Helper constructor for tab
  factory MyBookingFilterRequest.forTab(BookingStatus status) {
    return MyBookingFilterRequest(status: status);
  }

  MyBookingFilterRequest copyWith({
    BookingStatus? status,
    String? paymentStatus,
    String? fromDate,
    String? toDate,
    String? fromProvince,
    String? toProvince,
    int? operatorId,
    String? keyword,
    double? minPrice,
    double? maxPrice,
  }) {
    return MyBookingFilterRequest(
      status: status ?? this.status,
      paymentStatus: paymentStatus ?? this.paymentStatus,
      fromDate: fromDate ?? this.fromDate,
      toDate: toDate ?? this.toDate,
      fromProvince: fromProvince ?? this.fromProvince,
      toProvince: toProvince ?? this.toProvince,
      operatorId: operatorId ?? this.operatorId,
      keyword: keyword ?? this.keyword,
      minPrice: minPrice ?? this.minPrice,
      maxPrice: maxPrice ?? this.maxPrice,
    );
  }

  static const MyBookingFilterRequest empty = MyBookingFilterRequest();

  @override
  List<Object?> get props => [
        status,
        paymentStatus,
        fromDate,
        toDate,
        fromProvince,
        toProvince,
        operatorId,
        keyword,
        minPrice,
        maxPrice,
      ];
}