// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'user_auth_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

UserAuthResponse _$UserAuthResponseFromJson(Map<String, dynamic> json) =>
    UserAuthResponse(
      uuid: json['uuid'] as String,
      email: json['email'] as String,
      role: $enumDecodeNullable(_$UserRoleEnumMap, json['role']),
      userName: json['userName'] as String?,
      fullName: json['fullName'] as String?,
      avatarUrl: json['avatarUrl'] as String?,
      phoneNumber: json['phoneNumber'] as String?,
      isActive: json['isActive'] as bool,
    );

Map<String, dynamic> _$UserAuthResponseToJson(UserAuthResponse instance) =>
    <String, dynamic>{
      'uuid': instance.uuid,
      'email': instance.email,
      'role': _$UserRoleEnumMap[instance.role],
      'userName': instance.userName,
      'fullName': instance.fullName,
      'avatarUrl': instance.avatarUrl,
      'phoneNumber': instance.phoneNumber,
      'isActive': instance.isActive,
    };

const _$UserRoleEnumMap = {
  UserRole.client: 'CLIENT',
  UserRole.operator: 'OPERATOR',
  UserRole.admin: 'ADMIN',
};
