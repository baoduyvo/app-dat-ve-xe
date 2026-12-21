part of 'auth_bloc.dart';

sealed class AuthEvent extends Equatable {
  const AuthEvent();

  @override
  List<Object> get props => [];
}

class FetchDataEvent extends AuthEvent {
  final bool? isBiometricEnabled;
  final bool? isBiometricSupported;

  const FetchDataEvent({this.isBiometricEnabled, this.isBiometricSupported});

  @override
  List<Object> get props => [
    isBiometricEnabled ?? false,
    isBiometricSupported ?? false,
  ];
}

class DisableBiometricEvent extends AuthEvent {
  const DisableBiometricEvent();

  @override
  List<Object> get props => [];
}

class LogoutEvent extends AuthEvent {
  const LogoutEvent();

  @override
  List<Object> get props => [];
}
