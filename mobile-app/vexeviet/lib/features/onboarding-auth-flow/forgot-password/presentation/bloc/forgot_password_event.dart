part of 'forgot_password_bloc.dart';

sealed class ForgotPasswordEvent extends Equatable {
  const ForgotPasswordEvent();

  @override
  List<Object> get props => [];
}

class ForgotPasswordSubmitEvent extends ForgotPasswordEvent {
  final ForgotPasswordRequest request;

  const ForgotPasswordSubmitEvent({required this.request});

  @override
  List<Object> get props => [request];
}

class VerifyResetCodeEvent extends ForgotPasswordEvent {
  final VerifyResetCodeRequest request;

  const VerifyResetCodeEvent({required this.request});

  @override
  List<Object> get props => [request];
}

class ResetPasswordEvent extends ForgotPasswordEvent {
  final ResetPasswordRequest request;

  const ResetPasswordEvent({required this.request});

  @override
  List<Object> get props => [request];
}