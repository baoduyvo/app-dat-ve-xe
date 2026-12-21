import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/common/enums/user_role.dart';

part 'user_auth_response.g.dart';

@JsonSerializable()
class UserAuthResponse extends Equatable {
  final String uuid;
  final String email;
  final UserRole? role;
  final String? userName;
  final String? fullName;
  final String? avatarUrl;
  final String? phoneNumber;
  final bool isActive;

  const UserAuthResponse({
    required this.uuid,
    required this.email,
    this.role,
    this.userName,
    this.fullName,
    this.avatarUrl,
    this.phoneNumber,
    required this.isActive,
  });

  factory UserAuthResponse.fromJson(Map<String, dynamic> json) =>
      _$UserAuthResponseFromJson(json);

  Map<String, dynamic> toJson() => _$UserAuthResponseToJson(this);

  UserAuthResponse copyWith({
    String? uuid,
    String? email,
    UserRole? role,
    String? userName,
    String? fullName,
    String? avatarUrl,
    String? phoneNumber,
    bool? isActive,
  }) {
    return UserAuthResponse(
      uuid: uuid ?? this.uuid,
      email: email ?? this.email,
      role: role ?? this.role,
      userName: userName ?? this.userName,
      fullName: fullName ?? this.fullName,
      avatarUrl: avatarUrl ?? this.avatarUrl,
      phoneNumber: phoneNumber ?? this.phoneNumber,
      isActive: isActive ?? this.isActive,
    );
  }

  static const empty = UserAuthResponse(
    uuid: '',
    email: '',
    role: null,
    userName: null,
    fullName: '',
    avatarUrl: null,
    phoneNumber: null,
    isActive: false,
  );

  @override
  List<Object?> get props => [
    uuid,
    email,
    role,
    userName,
    fullName,
    avatarUrl,
    phoneNumber,
    isActive,
  ];
}
