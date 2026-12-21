import 'package:bloc/bloc.dart';
import 'package:equatable/equatable.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/enums/auth_social_provider.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:vexeviet/common/services/auth_service.dart';
import 'package:vexeviet/common/services/biometric_service.dart';
import 'package:vexeviet/common/storage/authen_storage.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_response.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/models/login_social_request.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/domain/repositories/login_repository.dart';

part 'login_event.dart';
part 'login_state.dart';

@injectable
class LoginBloc extends Bloc<LoginEvent, LoginState> {
  final AuthService authService;
  final LoginRepository loginRepository;
  final BiometricService biometricService;
  final AuthenStorage authenStorage;

  LoginBloc({
    required this.authService,
    required this.loginRepository,
    required this.biometricService,
    required this.authenStorage,
  }) : super(LoginState()) {
    on<LoginInitialEvent>(_onLoginInitial);
    on<LoginWithEmailEvent>(_onLoginWithEmail);
    on<LoginWithGoogleEvent>(_onLoginWithGoogle);
    on<LoginWithBiometricEvent>(_onLoginWithBiometric);
    on<EnableBiometricEvent>(_onEnableBiometric);
    on<CheckBiometricAvailabilityEvent>(_onCheckBiometricAvailability);
  }

  Future<void> _onLoginInitial(
    LoginInitialEvent event,
    Emitter<LoginState> emit,
  ) async {
    emit(state.copyWith(status: LoginStatus.success));
  }

  Future<void> _onLoginWithEmail(
    LoginWithEmailEvent event,
    Emitter<LoginState> emit,
  ) async {
    try {
      emit(state.copyWith(isLoading: true));
      final updatedLoginRequest = event.request;

      LoginResponse response = await loginRepository.loginWithEmail(
        updatedLoginRequest,
      );
      LoggerHelper.debug('Login successful: ${response.toJson()}');

      final shouldShow = await biometricService.shouldShowSetupPrompt();
      LoggerHelper.debug('shouldShow: $shouldShow');

      emit(
        state.copyWith(
          isLoading: false,
          loginSuccess: true,
          loginResponse: response,
          status: LoginStatus.success,
          shouldShowBiometricSetup: shouldShow,
          pendingBiometricEmail: event.request.email,
          pendingBiometricPassword: event.request.password,
        ),
      );
    } catch (e) {
      emit(
        state.copyWith(
          isLoading: false,
          loginSuccess: false,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onLoginWithGoogle(
    LoginWithGoogleEvent event,
    Emitter<LoginState> emit,
  ) async {
    try {
      emit(state.copyWith(loginGoogleStatus: LoginGoogleStatus.loading));

      final idToken = await authService.loginWithGoogle();
      if (idToken == null) {
        emit(
          state.copyWith(
            loginGoogleStatus: LoginGoogleStatus.failure,
            errorMessage: "Đăng nhập Google bị huỷ",
          ),
        );
        return;
      }

      final request = LoginSocialRequest(
        token: idToken,
        provider: AuthSocialProvider.google,
      );

      LoginResponse response = await loginRepository.loginWithSocial(request);
      LoggerHelper.debug('Login successful: ${response.toJson()}');

      emit(
        state.copyWith(
          loginGoogleStatus: LoginGoogleStatus.success,
          loginResponse: response,
          status: LoginStatus.success,
        ),
      );
    } catch (e) {
      emit(
        state.copyWith(
          loginGoogleStatus: LoginGoogleStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onLoginWithBiometric(
    LoginWithBiometricEvent event,
    Emitter<LoginState> emit,
  ) async {
    try {
      emit(state.copyWith(biometricLoginStatus: BiometricLoginStatus.loading));

      // Authenticate with biometric
      final result = await biometricService.authenticate();

      if (result != BiometricAuthResult.success) {
        final errorMessage = biometricService.getErrorMessage(result);
        emit(
          state.copyWith(
            biometricLoginStatus: BiometricLoginStatus.failure,
            errorMessage: errorMessage,
          ),
        );
        return;
      }

      // Get saved credentials
      final credentials = await authenStorage.getCredentials();
      if (credentials == null) {
        emit(
          state.copyWith(
            biometricLoginStatus: BiometricLoginStatus.failure,
            errorMessage: 'Không tìm thấy thông tin đăng nhập đã lưu',
          ),
        );
        return;
      }

      // Login with saved credentials
      final request = LoginRequest(
        email: credentials.email,
        password: credentials.password,
      );

      LoginResponse response = await loginRepository.loginWithEmail(request);
      LoggerHelper.debug('Biometric login successful');

      // Reset failed attempts on successful login
      biometricService.resetFailedAttempts();

      emit(
        state.copyWith(
          biometricLoginStatus: BiometricLoginStatus.success,
          loginSuccess: true,
          loginResponse: response,
          status: LoginStatus.success,
        ),
      );
    } catch (e) {
      LoggerHelper.error('Biometric login failed: $e');
      emit(
        state.copyWith(
          biometricLoginStatus: BiometricLoginStatus.failure,
          errorMessage: 'Đăng nhập thất bại. Vui lòng thử lại',
        ),
      );
    }
  }

  Future<void> _onEnableBiometric(
    EnableBiometricEvent event,
    Emitter<LoginState> emit,
  ) async {
    try {
      emit(
        state.copyWith(enableBiometricStatus: EnableBiometricStatus.loading),
      );

      final success = await biometricService.enableBiometricLogin(
        email: event.email,
        password: event.password,
      );

      if (success) {
        emit(
          state.copyWith(
            enableBiometricStatus: EnableBiometricStatus.success,
            isBiometricEnabled: true,
          ),
        );
      } else {
        emit(
          state.copyWith(
            enableBiometricStatus: EnableBiometricStatus.failure,
            errorMessage: 'Không thể bật đăng nhập bằng sinh trắc học',
          ),
        );
      }
    } catch (e) {
      LoggerHelper.error('Failed to enable biometric: $e');
      emit(
        state.copyWith(
          enableBiometricStatus: EnableBiometricStatus.failure,
          errorMessage: e.toString(),
        ),
      );
    }
  }

  Future<void> _onCheckBiometricAvailability(
    CheckBiometricAvailabilityEvent event,
    Emitter<LoginState> emit,
  ) async {
    try {
      final isEnabled = await biometricService.isBiometricLoginEnabled();
      final isSupported = await biometricService.isDeviceSupported();

      emit(
        state.copyWith(
          isBiometricEnabled: isEnabled,
          isBiometricSupported: isSupported,
        ),
      );
    } catch (e) {
      LoggerHelper.error('Failed to check biometric availability: $e');
    }
  }
}
