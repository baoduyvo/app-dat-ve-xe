import 'dart:io';
import 'package:dio/dio.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/models/shared/user_auth_response.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/model/request/change_password_request.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/model/request/update_profile_request.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/repository/customer_profile_repository.dart';

@Injectable(as: CustomerProfileRepository)
class CustomerProfileRepositoryImpl implements CustomerProfileRepository {
  final BaseApiClient baseApiClient;

  CustomerProfileRepositoryImpl({required this.baseApiClient});

  @override
  Future<UserAuthResponse> getProfile() async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.clientProfile,
      );

      LoggerHelper.info('getProfile response: ${response.data}');
      final dataResponse = response.data['data'];

      return UserAuthResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to getProfile: $e');
      throw Exception(e);
    }
  }

  @override
  Future<UserAuthResponse> updateProfile(UpdateProfileRequest request) async {
    try {
      final response = await baseApiClient.put(
        AppEndpoint.clientProfile,
        data: request.toJson(),
      );

      LoggerHelper.info('updateProfile response: ${response.data}');
      final dataResponse = response.data['data'];

      return UserAuthResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to updateProfile: $e');
      throw Exception(e);
    }
  }

  @override
  Future<UserAuthResponse> updateAvatar(File avatarFile) async {
    try {
      // Create multipart file
      final fileName = avatarFile.path.split('/').last;
      final formData = FormData.fromMap({
        'file': await MultipartFile.fromFile(
          avatarFile.path,
          filename: fileName,
        ),
      });

      final response = await baseApiClient.put(
        AppEndpoint.clientUpdateAvatar,
        data: formData,
        options: Options(
          headers: {
            'Content-Type': 'multipart/form-data',
          },
        ),
      );

      LoggerHelper.info('updateAvatar response: ${response.data}');
      final dataResponse = response.data['data'];

      return UserAuthResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to updateAvatar: $e');
      throw Exception(e);
    }
  }

  @override
  Future<void> changePassword(ChangePasswordRequest request) async {
    try {
      await baseApiClient.put(
        AppEndpoint.clientChangePassword,
        data: request.toJson(),
      );

      LoggerHelper.info('Password changed successfully');
    } catch (e) {
      LoggerHelper.error('Failed to changePassword: $e');
      throw Exception(e);
    }
  }
}