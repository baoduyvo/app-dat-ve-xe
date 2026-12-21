part of 'login_bloc.dart';

abstract class LoginEvent extends Equatable {
  @override
  List<Object?> get props => [];
}

class LoginInitialEvent extends LoginEvent {}

class LoginWithEmailEvent extends LoginEvent {
  final LoginRequest request;

  LoginWithEmailEvent({required this.request});

  @override
  List<Object?> get props => [request];
}

class LoginWithGoogleEvent extends LoginEvent {
  LoginWithGoogleEvent();

  @override
  List<Object?> get props => [];
}

final class LoginWithBiometricEvent extends LoginEvent {}

final class EnableBiometricEvent extends LoginEvent {
  final String email;
  final String password;

   EnableBiometricEvent({
    required this.email,
    required this.password,
  });

  @override
  List<Object?> get props => [email, password];
}

final class CheckBiometricAvailabilityEvent extends LoginEvent {}
