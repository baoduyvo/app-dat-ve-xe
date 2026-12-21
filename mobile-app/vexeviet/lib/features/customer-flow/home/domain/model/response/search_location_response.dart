import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'search_location_response.g.dart';

@JsonSerializable()
class SearchLocationResponse extends Equatable {
  final int id;
  final String locationName;

  const SearchLocationResponse({required this.id, required this.locationName});

  factory SearchLocationResponse.fromJson(Map<String, dynamic> json) =>
      _$SearchLocationResponseFromJson(json);

  Map<String, dynamic> toJson() => _$SearchLocationResponseToJson(this);

  SearchLocationResponse copyWith({int? id, String? locationName}) {
    return SearchLocationResponse(
      id: id ?? this.id,
      locationName: locationName ?? this.locationName,
    );
  }

  static const empty = SearchLocationResponse(id: -1, locationName: '');

  @override
  List<Object?> get props => [id, locationName];
}
