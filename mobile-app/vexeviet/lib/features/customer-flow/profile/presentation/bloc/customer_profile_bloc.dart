import 'dart:io';
import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/models/shared/user_auth_response.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/model/request/change_password_request.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/model/request/update_profile_request.dart';
import 'package:vexeviet/features/customer-flow/profile/domain/repository/customer_profile_repository.dart';

part 'customer_profile_event.dart';
part 'customer_profile_state.dart';

@injectable
class CustomerProfileBloc
    extends Bloc<CustomerProfileEvent, CustomerProfileState> {
  final CustomerProfileRepository customerProfileRepo;

  CustomerProfileBloc({required this.customerProfileRepo})
      : super(const CustomerProfileState()) {
    on<GetProfileEvent>(_onGetProfile);
    on<UpdateProfileEvent>(_onUpdateProfile);
    on<UpdateAvatarEvent>(_onUpdateAvatar);
    on<ChangePasswordEvent>(_onChangePassword);
  }

  Future<void> _onGetProfile(
    GetProfileEvent event,
    Emitter<CustomerProfileState> emit,
  ) async {
    emit(state.copyWith(status: CustomerProfileStatus.loading));

    try {
      final profile = await customerProfileRepo.getProfile();

      emit(state.copyWith(
        status: CustomerProfileStatus.success,
        profile: profile,
      ));
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onGetProfile: $e');
      emit(state.copyWith(
        status: CustomerProfileStatus.failure,
        errorMessage: e.toString(),
      ));
    }
  }

  Future<void> _onUpdateProfile(
    UpdateProfileEvent event,
    Emitter<CustomerProfileState> emit,
  ) async {
    emit(state.copyWith(updateProfileStatus: UpdateProfileStatus.loading));

    try {
      final profile = await customerProfileRepo.updateProfile(event.request);

      emit(state.copyWith(
        updateProfileStatus: UpdateProfileStatus.success,
        profile: profile,
      ));
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onUpdateProfile: $e');
      emit(state.copyWith(
        updateProfileStatus: UpdateProfileStatus.failure,
        errorMessage: e.toString(),
      ));
    }
  }

  Future<void> _onUpdateAvatar(
    UpdateAvatarEvent event,
    Emitter<CustomerProfileState> emit,
  ) async {
    emit(state.copyWith(updateAvatarStatus: UpdateAvatarStatus.loading));

    try {
      final profile = await customerProfileRepo.updateAvatar(event.avatarFile);

      emit(state.copyWith(
        updateAvatarStatus: UpdateAvatarStatus.success,
        profile: profile,
      ));
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onUpdateAvatar: $e');
      emit(state.copyWith(
        updateAvatarStatus: UpdateAvatarStatus.failure,
        errorMessage: e.toString(),
      ));
    }
  }

  Future<void> _onChangePassword(
    ChangePasswordEvent event,
    Emitter<CustomerProfileState> emit,
  ) async {
    emit(state.copyWith(changePasswordStatus: ChangePasswordStatus.loading));

    try {
      await customerProfileRepo.changePassword(event.request);

      emit(state.copyWith(
        changePasswordStatus: ChangePasswordStatus.success,
      ));
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onChangePassword: $e');
      emit(state.copyWith(
        changePasswordStatus: ChangePasswordStatus.failure,
        errorMessage: e.toString(),
      ));
    }
  }
}