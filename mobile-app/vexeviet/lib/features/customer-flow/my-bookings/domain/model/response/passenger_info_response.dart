import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'passenger_info_response.g.dart';

@JsonSerializable()
class PassengerInfoResponse extends Equatable {
  final String name;
  final String phone;
  final String email;

  const PassengerInfoResponse({
    required this.name,
    required this.phone,
    required this.email,
  });

  factory PassengerInfoResponse.fromJson(Map<String, dynamic> json) =>
      _$PassengerInfoResponseFromJson(json);

  Map<String, dynamic> toJson() => _$PassengerInfoResponseToJson(this);

  static const empty = PassengerInfoResponse(
    name: '',
    phone: '',
    email: '',
  );

  @override
  List<Object?> get props => [name, phone, email];
}