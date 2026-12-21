import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/models/shared/user_auth_response.dart';
import 'package:vexeviet/common/services/auth_service.dart';

part 'auth_event.dart';
part 'auth_state.dart';

@LazySingleton()
class AuthBloc extends Bloc<AuthEvent, AuthState> {
  final AuthService authService;

  AuthBloc({required this.authService}) : super(const AuthState()) {
    on<FetchDataEvent>(_fetchData);
    on<DisableBiometricEvent>(_onDisableBiometric);
    on<LogoutEvent>(_onLogout);
  }

  Future<void> _fetchData(FetchDataEvent event, Emitter<AuthState> emit) async {
    emit(state.copyWith(status: AuthStatus.loading));
    try {
      final future = await Future.wait([
        authService.restoreSession(),
        authService.isBiometricSupported(),
        authService.isBiometricQuickLoginAvailable(),
      ]);

      final user = future[0] as UserAuthResponse?;
      final isBiometricSupported = future[1] as bool;
      final isBiometricEnabled = future[2] as bool;

      print('user.avatarUrl: ${user?.avatarUrl}');

      if (user != null) {
        emit(
          state.copyWith(
            status: AuthStatus.authenticated,
            userAuth: user,
            isBiometricEnabled: event.isBiometricEnabled ?? isBiometricEnabled,
            isBiometricSupported:
                event.isBiometricSupported ?? isBiometricSupported,
          ),
        );
      } else {
        emit(state.copyWith(status: AuthStatus.unauthenticated));
      }
    } catch (e) {
      emit(state.copyWith(status: AuthStatus.error));
    }
  }

  Future<void> _onDisableBiometric(
    DisableBiometricEvent event,
    Emitter<AuthState> emit,
  ) async {
    try {
      await authService.disableBiometric();

      emit(state.copyWith(isBiometricEnabled: false));
    } catch (e) {
      LoggerHelper.error('Disable biometric failed: $e');
    }
  }

  Future<void> _onLogout(LogoutEvent event, Emitter<AuthState> emit) async {
    emit(state.copyWith(status: AuthStatus.loading));
    try {
      final isBiometricEnabled = await authService
          .isBiometricQuickLoginAvailable();

      if (isBiometricEnabled) {
        await authService.softLogout();
        emit(state.copyWith(status: AuthStatus.unauthenticated));
      } else {
        await authService.logout();
        emit(state.copyWith(status: AuthStatus.unauthenticated));
      }
    } catch (e) {
      LoggerHelper.error('Failed to logout: $e');
      emit(state.copyWith(status: AuthStatus.error));
    }
  }
}
