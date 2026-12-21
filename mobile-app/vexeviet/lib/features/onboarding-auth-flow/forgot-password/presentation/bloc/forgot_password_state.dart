part of 'forgot_password_bloc.dart';

enum ForgotPasswordStatus { initial, loading, success, failure }
enum VerifyResetCodeStatus { initial, loading, success, failure }
enum ResetPasswordStatus { initial, loading, success, failure }

class ForgotPasswordState extends Equatable {
  final ForgotPasswordStatus forgotStatus;
  final String? userEmail;
  
  final ForgotPasswordResponse forgotResponse;

  final VerifyResetCodeStatus verifyStatus;
  final VerifyResetCodeResponse verifyResponse;

  final ResetPasswordStatus resetStatus;
  final ResetPasswordResponse resetResponse;

  final String errorMessage;

  const ForgotPasswordState({
    this.forgotStatus = ForgotPasswordStatus.initial,
    this.forgotResponse = ForgotPasswordResponse.empty,
    this.userEmail,
    this.verifyStatus = VerifyResetCodeStatus.initial,
    this.verifyResponse = VerifyResetCodeResponse.empty,
    this.resetStatus = ResetPasswordStatus.initial,
    this.resetResponse = ResetPasswordResponse.empty,
    this.errorMessage = '',
  });

  ForgotPasswordState copyWith({
    ForgotPasswordStatus? forgotStatus,
    ForgotPasswordResponse? forgotResponse,
    String? userEmail,
    VerifyResetCodeStatus? verifyStatus,
    VerifyResetCodeResponse? verifyResponse,
    ResetPasswordStatus? resetStatus,
    ResetPasswordResponse? resetResponse,
    String? errorMessage,
  }) {
    return ForgotPasswordState(
      forgotStatus: forgotStatus ?? this.forgotStatus,
      forgotResponse: forgotResponse ?? this.forgotResponse,
      userEmail: userEmail ?? this.userEmail,
      verifyStatus: verifyStatus ?? this.verifyStatus,
      verifyResponse: verifyResponse ?? this.verifyResponse,
      resetStatus: resetStatus ?? this.resetStatus,
      resetResponse: resetResponse ?? this.resetResponse,
      errorMessage: errorMessage ?? this.errorMessage,
    );
  }

  @override
  List<Object?> get props => [
        forgotStatus,
        forgotResponse,
        userEmail,
        verifyStatus,
        verifyResponse,
        resetStatus,
        resetResponse,
        errorMessage,
      ];
}