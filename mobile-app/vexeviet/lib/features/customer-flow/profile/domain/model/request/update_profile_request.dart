import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'update_profile_request.g.dart';

@JsonSerializable()
class UpdateProfileRequest extends Equatable {
  final String fullName;
  final String phoneNumber;

  const UpdateProfileRequest({
    required this.fullName,
    required this.phoneNumber,
  });

  factory UpdateProfileRequest.fromJson(Map<String, dynamic> json) =>
      _$UpdateProfileRequestFromJson(json);

  Map<String, dynamic> toJson() => _$UpdateProfileRequestToJson(this);

  UpdateProfileRequest copyWith({String? fullName, String? phoneNumber}) {
    return UpdateProfileRequest(
      fullName: fullName ?? this.fullName,
      phoneNumber: phoneNumber ?? this.phoneNumber,
    );
  }

  static const empty = UpdateProfileRequest(fullName: '', phoneNumber: '');

  @override
  List<Object?> get props => [fullName, phoneNumber];
}
