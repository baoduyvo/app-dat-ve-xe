import 'dart:io';
import 'package:vexeviet/common/models/shared/user_auth_response.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/model/request/change_password_request.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/model/request/update_profile_request.dart';

abstract class CustomerProfileRepository {
  
  Future<UserAuthResponse> getProfile();

  Future<UserAuthResponse> updateProfile(UpdateProfileRequest request);

  Future<UserAuthResponse> updateAvatar(File avatarFile);

  Future<void> changePassword(ChangePasswordRequest request);
}
