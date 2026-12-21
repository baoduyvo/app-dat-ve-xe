import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'pickup_dropoff_response.g.dart';

@JsonSerializable()
class PickupDropoffResponse extends Equatable {
  final int id;
  final String name;
  final String address;
  final int order;

  const PickupDropoffResponse({
    required this.id,
    required this.name,
    required this.address,
    required this.order,
  });

  factory PickupDropoffResponse.fromJson(Map<String, dynamic> json) =>
      _$PickupDropoffResponseFromJson(json);

  Map<String, dynamic> toJson() => _$PickupDropoffResponseToJson(this);

  PickupDropoffResponse copyWith({
    int? id,
    String? name,
    String? address,
    int? order,
  }) {
    return PickupDropoffResponse(
      id: id ?? this.id,
      name: name ?? this.name,
      address: address ?? this.address,
      order: order ?? this.order,
    );
  }

  static const empty = PickupDropoffResponse(
    id: -1,
    name: '',
    address: '',
    order: 0,
  );

  @override
  List<Object?> get props => [id, name, address, order];
}
