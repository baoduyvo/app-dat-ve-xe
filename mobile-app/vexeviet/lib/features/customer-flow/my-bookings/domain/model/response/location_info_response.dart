import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'location_info_response.g.dart';

@JsonSerializable()
class LocationInfoResponse extends Equatable {
  final String name;
  final String address;

  const LocationInfoResponse({
    required this.name,
    required this.address,
  });

  factory LocationInfoResponse.fromJson(Map<String, dynamic> json) =>
      _$LocationInfoResponseFromJson(json);

  Map<String, dynamic> toJson() => _$LocationInfoResponseToJson(this);

  static const empty = LocationInfoResponse(
    name: '',
    address: '',
  );

  @override
  List<Object?> get props => [name, address];
}