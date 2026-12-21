part of 'register_bloc.dart';

abstract class RegisterEvent extends Equatable {
  const RegisterEvent();

  @override
  List<Object> get props => [];
}

class RegisterInitialEvent extends RegisterEvent {}


class RegisterSubmitEvent extends RegisterEvent {
  final RegisterRequest request;

  const RegisterSubmitEvent({required this.request});

  @override
  List<Object> get props => [request];
}

class VerifyEmailEvent extends RegisterEvent {
  final VerifyEmailRequest request;

  const VerifyEmailEvent({required this.request});

  @override
  List<Object> get props => [request];
}

class ResendOtpEvent extends RegisterEvent {
  final ResendOtpRequest request;

  const ResendOtpEvent({required this.request});

  @override
  List<Object> get props => [request];
}
