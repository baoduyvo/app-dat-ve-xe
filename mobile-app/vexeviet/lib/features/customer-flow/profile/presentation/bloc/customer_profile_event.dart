part of 'customer_profile_bloc.dart';

sealed class CustomerProfileEvent extends Equatable {
  const CustomerProfileEvent();

  @override
  List<Object> get props => [];
}

class GetProfileEvent extends CustomerProfileEvent {
  const GetProfileEvent();

  @override
  List<Object> get props => [];
}

class UpdateProfileEvent extends CustomerProfileEvent {
  final UpdateProfileRequest request;

  const UpdateProfileEvent(this.request);

  @override
  List<Object> get props => [request];
}

class UpdateAvatarEvent extends CustomerProfileEvent {
  final File avatarFile;

  const UpdateAvatarEvent(this.avatarFile);

  @override
  List<Object> get props => [avatarFile];
}

class ChangePasswordEvent extends CustomerProfileEvent {
  final ChangePasswordRequest request;

  const ChangePasswordEvent(this.request);

  @override
  List<Object> get props => [request];
}