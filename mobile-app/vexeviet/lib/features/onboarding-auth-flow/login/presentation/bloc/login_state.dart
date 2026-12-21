part of 'login_bloc.dart';

enum LoginStatus { initial, loading, success, failure }

enum LoginGoogleStatus { initial, loading, success, failure }

enum BiometricLoginStatus { initial, loading, success, failure }

enum EnableBiometricStatus { initial, loading, success, failure }

class LoginState extends Equatable {
  final LoginStatus status;
  final String errorMessage;
  final bool isLoading;

  final bool loginSuccess;
  final LoginGoogleStatus loginGoogleStatus;
  final LoginResponse loginResponse;

  final BiometricLoginStatus biometricLoginStatus;
  final EnableBiometricStatus enableBiometricStatus;

  final bool isBiometricEnabled;
  final bool isBiometricSupported;
  final bool shouldShowBiometricSetup;
  final String? pendingBiometricEmail;
  final String? pendingBiometricPassword;

  const LoginState({
    this.status = LoginStatus.initial,
    this.errorMessage = '',
    this.isLoading = false,
    this.loginSuccess = false,
    this.loginGoogleStatus = LoginGoogleStatus.initial,
    this.loginResponse = LoginResponse.empty,
    this.biometricLoginStatus = BiometricLoginStatus.initial,
    this.enableBiometricStatus = EnableBiometricStatus.initial,
    this.isBiometricEnabled = false,
    this.isBiometricSupported = false,
    this.shouldShowBiometricSetup = false,
    this.pendingBiometricEmail,
    this.pendingBiometricPassword,
  });

  LoginState copyWith({
    LoginStatus? status,
    String? errorMessage,
    bool? isLoading,
    bool? loginSuccess,
    LoginGoogleStatus? loginGoogleStatus,
    LoginResponse? loginResponse,
    BiometricLoginStatus? biometricLoginStatus,
    EnableBiometricStatus? enableBiometricStatus,
    bool? isBiometricEnabled,
    bool? isBiometricSupported,
    bool? shouldShowBiometricSetup,
    String? pendingBiometricEmail,
    String? pendingBiometricPassword,
  }) {
    return LoginState(
      status: status ?? this.status,
      errorMessage: errorMessage ?? this.errorMessage,
      isLoading: isLoading ?? this.isLoading,
      loginSuccess: loginSuccess ?? this.loginSuccess,
      loginGoogleStatus: loginGoogleStatus ?? this.loginGoogleStatus,
      loginResponse: loginResponse ?? this.loginResponse,
      biometricLoginStatus: biometricLoginStatus ?? this.biometricLoginStatus,
      enableBiometricStatus:
          enableBiometricStatus ?? this.enableBiometricStatus,
      isBiometricEnabled: isBiometricEnabled ?? this.isBiometricEnabled,
      isBiometricSupported: isBiometricSupported ?? this.isBiometricSupported,
      shouldShowBiometricSetup:
          shouldShowBiometricSetup ?? this.shouldShowBiometricSetup,
      pendingBiometricEmail:
          pendingBiometricEmail ?? this.pendingBiometricEmail,
      pendingBiometricPassword:
          pendingBiometricPassword ?? this.pendingBiometricPassword,
    );
  }

  @override
  List<Object?> get props => [
    status,
    errorMessage,
    isLoading,
    loginSuccess,
    loginGoogleStatus,
    loginResponse,
    biometricLoginStatus,
    enableBiometricStatus,
    isBiometricEnabled,
    isBiometricSupported,
    shouldShowBiometricSetup,
    pendingBiometricEmail,
    pendingBiometricPassword,
  ];
}
