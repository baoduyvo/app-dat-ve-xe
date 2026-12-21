part of 'customer_profile_bloc.dart';

enum CustomerProfileStatus { initial, loading, success, failure }

enum UpdateProfileStatus { initial, loading, success, failure }

enum UpdateAvatarStatus { initial, loading, success, failure }

enum ChangePasswordStatus { initial, loading, success, failure }

class CustomerProfileState extends Equatable {
  final UserAuthResponse profile;
  final CustomerProfileStatus status;

  final UpdateProfileStatus updateProfileStatus;
  final UpdateAvatarStatus updateAvatarStatus;
  final ChangePasswordStatus changePasswordStatus;

  final String errorMessage;

  const CustomerProfileState({
    this.profile = UserAuthResponse.empty,
    this.status = CustomerProfileStatus.initial,
    this.updateProfileStatus = UpdateProfileStatus.initial,
    this.updateAvatarStatus = UpdateAvatarStatus.initial,
    this.changePasswordStatus = ChangePasswordStatus.initial,
    this.errorMessage = '',
  });

  CustomerProfileState copyWith({
    UserAuthResponse? profile,
    CustomerProfileStatus? status,
    UpdateProfileStatus? updateProfileStatus,
    UpdateAvatarStatus? updateAvatarStatus,
    ChangePasswordStatus? changePasswordStatus,
    String? errorMessage,
  }) {
    return CustomerProfileState(
      profile: profile ?? this.profile,
      status: status ?? this.status,
      updateProfileStatus: updateProfileStatus ?? this.updateProfileStatus,
      updateAvatarStatus: updateAvatarStatus ?? this.updateAvatarStatus,
      changePasswordStatus: changePasswordStatus ?? this.changePasswordStatus,
      errorMessage: errorMessage ?? this.errorMessage,
    );
  }

  @override
  List<Object?> get props => [
    profile,
    status,
    updateProfileStatus,
    updateAvatarStatus,
    changePasswordStatus,
    errorMessage,
  ];
}
