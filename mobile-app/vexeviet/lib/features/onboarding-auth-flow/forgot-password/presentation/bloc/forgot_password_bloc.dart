import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/forgot_password_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/verify_reset_code_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/request/reset_password_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/response/forgot_password_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/response/verify_reset_code_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/model/response/reset_password_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/domain/repository/forgot_password_repository.dart';

part 'forgot_password_event.dart';
part 'forgot_password_state.dart';

@injectable
class ForgotPasswordBloc
    extends Bloc<ForgotPasswordEvent, ForgotPasswordState> {
  final ForgotPasswordRepository forgotPasswordRepo;

  ForgotPasswordBloc({required this.forgotPasswordRepo})
      : super(const ForgotPasswordState()) {
    on<ForgotPasswordSubmitEvent>(_onForgotPasswordSubmit);
    on<VerifyResetCodeEvent>(_onVerifyResetCode);
    on<ResetPasswordEvent>(_onResetPassword);
  }

  Future<void> _onForgotPasswordSubmit(
    ForgotPasswordSubmitEvent event,
    Emitter<ForgotPasswordState> emit,
  ) async {
    emit(state.copyWith(forgotStatus: ForgotPasswordStatus.loading));

    try {
      final response =
          await forgotPasswordRepo.forgotPassword(event.request);
      LoggerHelper.debug('Forgot password successful: ${response.toJson()}');

      emit(
        state.copyWith(
          forgotStatus: ForgotPasswordStatus.success,
          forgotResponse: response,
          userEmail: event.request.email,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onForgotPasswordSubmit: $e');
      emit(
        state.copyWith(
          forgotStatus: ForgotPasswordStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onVerifyResetCode(
    VerifyResetCodeEvent event,
    Emitter<ForgotPasswordState> emit,
  ) async {
    emit(state.copyWith(verifyStatus: VerifyResetCodeStatus.loading));

    try {
      final response =
          await forgotPasswordRepo.verifyResetCode(event.request);
      LoggerHelper.debug('Verify reset code successful: ${response.toJson()}');

      emit(
        state.copyWith(
          verifyStatus: VerifyResetCodeStatus.success,
          verifyResponse: response,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onVerifyResetCode: $e');
      emit(
        state.copyWith(
          verifyStatus: VerifyResetCodeStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onResetPassword(
    ResetPasswordEvent event,
    Emitter<ForgotPasswordState> emit,
  ) async {
    emit(state.copyWith(resetStatus: ResetPasswordStatus.loading));

    try {
      final response =
          await forgotPasswordRepo.resetPassword(event.request);
      LoggerHelper.debug('Reset password successful: ${response.toJson()}');

      emit(
        state.copyWith(
          resetStatus: ResetPasswordStatus.success,
          resetResponse: response,
        ),
      );
    } catch (e) {
      LoggerHelper.error('[Bloc] Error from _onResetPassword: $e');
      emit(
        state.copyWith(
          resetStatus: ResetPasswordStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }
}