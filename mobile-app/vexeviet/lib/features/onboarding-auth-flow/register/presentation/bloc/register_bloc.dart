import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/register_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/resend_otp_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/request/verify_email_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/response/resend_otp_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/models/response/verify_email_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/domain/repositories/register_repository.dart';

part 'register_event.dart';
part 'register_state.dart';

@injectable
class RegisterBloc extends Bloc<RegisterEvent, RegisterState> {
  final RegisterRepository registerRepository;

  RegisterBloc({required this.registerRepository})
    : super(const RegisterState()) {
    on<RegisterInitialEvent>(_onRegisterInitial);
    on<RegisterSubmitEvent>(_onRegisterSubmit);
    on<VerifyEmailEvent>(_onVerifyEmail);
        on<ResendOtpEvent>(_onResendOtp);
  }

  Future<void> _onRegisterInitial(
    RegisterInitialEvent event,
    Emitter<RegisterState> emit
  ) async {
    emit(state.copyWith(status: RegisterStatus.success));
  }

  Future<void> _onRegisterSubmit(
    RegisterSubmitEvent event,
    Emitter<RegisterState> emit,
  ) async {
    try {
      emit(state.copyWith(isLoading: true));

      final response = await registerRepository.register(event.request);
      LoggerHelper.debug('Register successful: ${response.toJson()}');

      emit(state.copyWith(isLoading: false, registerSuccess: true));
    } catch (e) {
      emit(
        state.copyWith(
          isLoading: false,
          registerSuccess: false,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onVerifyEmail(
    VerifyEmailEvent event,
    Emitter<RegisterState> emit,
  ) async {
    emit(state.copyWith(verifyStatus: VerifyEmailStatus.loading));

    try {
      final response = await registerRepository.verifyEmail(event.request);
      LoggerHelper.debug('Verify email successful: ${response.toJson()}');

      emit(
        state.copyWith(
          verifyStatus: VerifyEmailStatus.success,
          verifyResponse: response,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onVerifyEmail: $e');
      emit(
        state.copyWith(
          verifyStatus: VerifyEmailStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onResendOtp(
    ResendOtpEvent event,
    Emitter<RegisterState> emit,
  ) async {
    emit(state.copyWith(resendStatus: ResendOtpStatus.loading));

    try {
      final response = await registerRepository.resendOtp(event.request);
      LoggerHelper.debug('Resend OTP successful: ${response.toJson()}');

      emit(
        state.copyWith(
          resendStatus: ResendOtpStatus.success,
          resendResponse: response,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onResendOtp: $e');
      emit(
        state.copyWith(
          resendStatus: ResendOtpStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }
}
