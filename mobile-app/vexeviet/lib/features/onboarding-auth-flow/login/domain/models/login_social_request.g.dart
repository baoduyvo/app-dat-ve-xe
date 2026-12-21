// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'login_social_request.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

LoginSocialRequest _$LoginSocialRequestFromJson(Map<String, dynamic> json) =>
    LoginSocialRequest(
      token: json['token'] as String,
      provider: $enumDecode(_$AuthSocialProviderEnumMap, json['provider']),
    );

Map<String, dynamic> _$LoginSocialRequestToJson(LoginSocialRequest instance) =>
    <String, dynamic>{
      'token': instance.token,
      'provider': _$AuthSocialProviderEnumMap[instance.provider]!,
    };

const _$AuthSocialProviderEnumMap = {
  AuthSocialProvider.google: 'GOOGLE',
  AuthSocialProvider.facebook: 'FACEBOOK',
};
