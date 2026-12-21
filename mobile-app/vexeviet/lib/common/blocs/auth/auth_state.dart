part of 'auth_bloc.dart';

enum AuthStatus {
  initial,
  loading,
  authenticated,
  unauthenticated,
  error,
  expired,
}

class AuthState extends Equatable {
  final AuthStatus status;
  final UserAuthResponse userAuth;
  final bool isBiometricEnabled;
  final bool isBiometricSupported;

  const AuthState({
    this.status = AuthStatus.initial,
    this.userAuth = UserAuthResponse.empty,
    this.isBiometricEnabled = false,
    this.isBiometricSupported = false,
  });

  AuthState copyWith({
    AuthStatus? status,
    UserAuthResponse? userAuth,
    bool? isBiometricEnabled,
    bool? isBiometricSupported,
  }) {
    return AuthState(
      status: status ?? this.status,
      userAuth: userAuth ?? this.userAuth,
      isBiometricEnabled: isBiometricEnabled ?? this.isBiometricEnabled,
      isBiometricSupported: isBiometricSupported ?? this.isBiometricSupported,
    );
  }

  @override
  List<Object?> get props => [
        status,
        userAuth,
        isBiometricEnabled,
        isBiometricSupported,
      ];
}
