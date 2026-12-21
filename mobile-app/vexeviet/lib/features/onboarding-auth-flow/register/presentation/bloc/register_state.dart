part of 'register_bloc.dart';

enum RegisterStatus { initial, loading, success, failure }

enum VerifyEmailStatus { initial, loading, success, failure }

enum ResendOtpStatus { initial, loading, success, failure }

class RegisterState extends Equatable {
  final RegisterStatus status;
  final bool isLoading;
  final bool registerSuccess;
  final String errorMessage;

  final VerifyEmailStatus verifyStatus;
  final VerifyEmailResponse verifyResponse;

  final ResendOtpStatus resendStatus;
  final ResendOtpResponse resendResponse;

  const RegisterState({
    this.status = RegisterStatus.initial,
    this.isLoading = false,
    this.registerSuccess = false,
    this.errorMessage = '',
    this.verifyStatus = VerifyEmailStatus.initial,
    this.verifyResponse = VerifyEmailResponse.empty,
    this.resendStatus = ResendOtpStatus.initial,
    this.resendResponse = ResendOtpResponse.empty,
  });

  RegisterState copyWith({
    RegisterStatus? status,
    bool? isLoading,
    bool? registerSuccess,
    String? errorMessage,
    VerifyEmailStatus? verifyStatus,
    VerifyEmailResponse? verifyResponse,
    ResendOtpStatus? resendStatus,
    ResendOtpResponse? resendResponse,
  }) {
    return RegisterState(
      status: status ?? this.status,
      isLoading: isLoading ?? this.isLoading,
      registerSuccess: registerSuccess ?? this.registerSuccess,
      errorMessage: errorMessage ?? this.errorMessage,
      verifyStatus: verifyStatus ?? this.verifyStatus,
      verifyResponse: verifyResponse ?? this.verifyResponse,
      resendStatus: resendStatus ?? this.resendStatus,
      resendResponse: resendResponse ?? this.resendResponse,
    );
  }

  @override
  List<Object?> get props => [
    status,
    isLoading,
    registerSuccess,
    errorMessage,
    verifyStatus,
    verifyResponse,
    resendStatus,
    resendResponse,
  ];
}
