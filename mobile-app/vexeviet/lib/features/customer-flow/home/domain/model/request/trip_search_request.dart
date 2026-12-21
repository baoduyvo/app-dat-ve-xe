import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'trip_search_request.g.dart';

@JsonSerializable()
class TripSearchRequest extends Equatable {
  final String? fromProvince;
  final String? toProvince;
  final String? fromDate;
  final String? toDate;

  const TripSearchRequest({
    this.fromProvince,
    this.toProvince,
    this.fromDate,
    this.toDate,
  });

  factory TripSearchRequest.fromJson(Map<String, dynamic> json) =>
      _$TripSearchRequestFromJson(json);

  Map<String, dynamic> toJson() => _$TripSearchRequestToJson(this);

  TripSearchRequest copyWith({
    String? fromProvince,
    String? toProvince,
    String? fromDate,
    String? toDate,
  }) {
    return TripSearchRequest(
      fromProvince: fromProvince ?? this.fromProvince,
      toProvince: toProvince ?? this.toProvince,
      fromDate: fromDate ?? this.fromDate,
      toDate: toDate ?? this.toDate,
    );
  }

  static const empty = TripSearchRequest();

  @override
  List<Object?> get props => [fromProvince, toProvince, fromDate, toDate];
}
