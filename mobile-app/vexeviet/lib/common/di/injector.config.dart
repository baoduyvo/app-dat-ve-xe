// dart format width=80
// GENERATED CODE - DO NOT MODIFY BY HAND

// **************************************************************************
// InjectableConfigGenerator
// **************************************************************************

// ignore_for_file: type=lint
// coverage:ignore-file

// ignore_for_file: no_leading_underscores_for_library_prefixes
import 'package:flutter_secure_storage/flutter_secure_storage.dart' as _i558;
import 'package:get_it/get_it.dart' as _i174;
import 'package:injectable/injectable.dart' as _i526;
import 'package:local_auth/local_auth.dart' as _i152;

import '../../features/customer-flow/home/domain/repository/booking_ticket_repository.dart'
    as _i627;
import '../../features/customer-flow/home/domain/repository/home_repository.dart'
    as _i278;
import '../../features/customer-flow/home/domain/repository/impl/booking_ticket_repository_impl.dart'
    as _i45;
import '../../features/customer-flow/home/domain/repository/impl/home_repository_impl.dart'
    as _i147;
import '../../features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart'
    as _i589;
import '../../features/customer-flow/home/presentation/blocs/home-client/home_client_bloc.dart'
    as _i1018;
import '../../features/customer-flow/my-bookings/domain/repository/impl/my_booking_repository_impl.dart'
    as _i1056;
import '../../features/customer-flow/my-bookings/domain/repository/my_booking_repository.dart'
    as _i973;
import '../../features/customer-flow/my-bookings/presentation/bloc/my_booking_bloc.dart'
    as _i17;
import '../../features/customer-flow/payment/domain/repository/impl/payment_repository_impl.dart'
    as _i523;
import '../../features/customer-flow/payment/domain/repository/payment_repository.dart'
    as _i948;
import '../../features/customer-flow/payment/presentation/bloc/payment_bloc.dart'
    as _i681;
import '../../features/customer-flow/profile/domain/repository/customer_profile_repository.dart'
    as _i413;
import '../../features/customer-flow/profile/domain/repository/impl/customer_profile_repository_impl.dart'
    as _i294;
import '../../features/customer-flow/profile/presentation/bloc/customer_profile_bloc.dart'
    as _i624;
import '../../features/onboarding-auth-flow/forgot-password/domain/repository/forgot_password_repository.dart'
    as _i6;
import '../../features/onboarding-auth-flow/forgot-password/domain/repository/impl/forgot_password_repository_impl.dart'
    as _i952;
import '../../features/onboarding-auth-flow/forgot-password/presentation/bloc/forgot_password_bloc.dart'
    as _i805;
import '../../features/onboarding-auth-flow/login/domain/repositories/impl/login_repository_impl.dart'
    as _i868;
import '../../features/onboarding-auth-flow/login/domain/repositories/login_repository.dart'
    as _i858;
import '../../features/onboarding-auth-flow/login/presentation/bloc/login_bloc.dart'
    as _i1015;
import '../../features/onboarding-auth-flow/register/domain/repositories/impl/register_repository_impl.dart'
    as _i420;
import '../../features/onboarding-auth-flow/register/domain/repositories/register_repository.dart'
    as _i380;
import '../../features/onboarding-auth-flow/register/presentation/bloc/register_bloc.dart'
    as _i105;
import '../../features/operator-flow/dashboard-manager/bloc/operator_dashboard_bloc.dart'
    as _i197;
import '../../features/operator-flow/profile/bloc/operator_register_bloc.dart'
    as _i225;
import '../../features/operator-flow/repositories/operator_repository.dart'
    as _i476;
import '../../features/operator-flow/repositories/operator_repository_impl.dart'
    as _i806;
import '../../features/operator-flow/trip/bloc/operator_routes_bloc.dart'
    as _i232;
import '../base/base_api_client.dart' as _i641;
import '../blocs/app-setting/app_setting_bloc.dart' as _i792;
import '../blocs/auth/auth_bloc.dart' as _i91;
import '../blocs/hold-countdown/hold_countdown_bloc.dart' as _i44;
import '../blocs/language/language_bloc.dart' as _i894;
import '../repositories/auth_repository.dart' as _i1002;
import '../services/auth_service.dart' as _i745;
import '../services/biometric_service.dart' as _i374;
import '../services/local_storage_service.dart' as _i527;
import '../services/websocket_service.dart' as _i555;
import '../storage/authen_storage.dart' as _i943;
import '../storage/biometric_settings_storage.dart' as _i529;
import '../storage/token_storage.dart' as _i973;
import 'modules/biometric_module.dart' as _i180;
import 'modules/storage_module.dart' as _i148;

extension GetItInjectableX on _i174.GetIt {
  // initializes the registration of main-scope dependencies inside of GetIt
  _i174.GetIt init({
    String? environment,
    _i526.EnvironmentFilter? environmentFilter,
  }) {
    final gh = _i526.GetItHelper(this, environment, environmentFilter);
    final storageModule = _$StorageModule();
    final localAuthenticationModule = _$LocalAuthenticationModule();
    gh.factory<_i894.LanguageBloc>(() => _i894.LanguageBloc());
    gh.singleton<_i44.HoldCountdownBloc>(() => _i44.HoldCountdownBloc());
    gh.singleton<_i555.WebSocketService>(() => _i555.WebSocketService());
    gh.lazySingleton<_i558.FlutterSecureStorage>(() => storageModule.storage);
    gh.lazySingleton<_i152.LocalAuthentication>(
      () => localAuthenticationModule.localAuthentication,
    );
    gh.lazySingleton<_i1002.AuthRepository>(() => _i1002.AuthRepository());
    gh.lazySingleton<_i792.AppSettingBloc>(() => _i792.AppSettingBloc());
    gh.lazySingleton<_i527.LocalStorageService>(
      () => _i527.LocalStorageService(),
    );
    gh.lazySingleton<_i641.BaseApiClient>(
      () => _i641.BaseApiClient(tokenStorage: gh<_i973.TokenStorage>()),
    );
    gh.factory<_i413.CustomerProfileRepository>(
      () => _i294.CustomerProfileRepositoryImpl(
        baseApiClient: gh<_i641.BaseApiClient>(),
      ),
    );
    gh.factory<_i278.HomeRepository>(
      () => _i147.HomeRepositoryImpl(baseApiClient: gh<_i641.BaseApiClient>()),
    );
    gh.lazySingleton<_i973.TokenStorage>(
      () => _i973.SecureTokenStorage(storage: gh<_i558.FlutterSecureStorage>()),
    );
    gh.lazySingleton<_i476.OperatorRepository>(
      () => _i806.OperatorRepositoryImpl(gh<_i641.BaseApiClient>()),
    );
    gh.lazySingleton<_i529.BiometricSettingsStorage>(
      () => _i529.BiometricSettingsStorage(
        storage: gh<_i558.FlutterSecureStorage>(),
      ),
    );
    gh.lazySingleton<_i943.AuthenStorage>(
      () => _i943.AuthenStorage(storage: gh<_i558.FlutterSecureStorage>()),
    );
    gh.factory<_i624.CustomerProfileBloc>(
      () => _i624.CustomerProfileBloc(
        customerProfileRepo: gh<_i413.CustomerProfileRepository>(),
      ),
    );
    gh.lazySingleton<_i374.BiometricService>(
      () => _i374.BiometricService(
        localAuth: gh<_i152.LocalAuthentication>(),
        authenStorage: gh<_i943.AuthenStorage>(),
        settingsStorage: gh<_i529.BiometricSettingsStorage>(),
      ),
    );
    gh.lazySingleton<_i745.AuthService>(
      () => _i745.AuthService(
        baseApiClient: gh<_i641.BaseApiClient>(),
        tokenStorage: gh<_i973.TokenStorage>(),
        authenStorage: gh<_i943.AuthenStorage>(),
        biometricService: gh<_i374.BiometricService>(),
      ),
    );
    gh.factory<_i948.PaymentRepository>(
      () =>
          _i523.PaymentRepositoryImpl(baseApiClient: gh<_i641.BaseApiClient>()),
    );
    gh.factory<_i973.MyBookingRepository>(
      () => _i1056.MyBookingRepositoryImpl(
        baseApiClient: gh<_i641.BaseApiClient>(),
      ),
    );
    gh.factory<_i197.OperatorDashboardBloc>(
      () => _i197.OperatorDashboardBloc(gh<_i476.OperatorRepository>()),
    );
    gh.factory<_i225.OperatorRegisterBloc>(
      () => _i225.OperatorRegisterBloc(gh<_i476.OperatorRepository>()),
    );
    gh.factory<_i232.OperatorRoutesBloc>(
      () => _i232.OperatorRoutesBloc(gh<_i476.OperatorRepository>()),
    );
    gh.factory<_i380.RegisterRepository>(
      () => _i420.RegisterRepositoryImpl(apiClient: gh<_i641.BaseApiClient>()),
    );
    gh.factory<_i6.ForgotPasswordRepository>(
      () => _i952.ForgotPasswordRepositoryImpl(
        apiClient: gh<_i641.BaseApiClient>(),
      ),
    );
    gh.factory<_i858.LoginRepository>(
      () => _i868.LoginRepositoryImpl(
        baseApiClient: gh<_i641.BaseApiClient>(),
        tokenStorage: gh<_i973.TokenStorage>(),
      ),
    );
    gh.factory<_i627.BookingTicketRepository>(
      () => _i45.BookingTicketRepositoryImpl(
        baseApiClient: gh<_i641.BaseApiClient>(),
      ),
    );
    gh.lazySingleton<_i91.AuthBloc>(
      () => _i91.AuthBloc(authService: gh<_i745.AuthService>()),
    );
    gh.factory<_i1018.HomeClientBloc>(
      () => _i1018.HomeClientBloc(homeRepository: gh<_i278.HomeRepository>()),
    );
    gh.factory<_i681.PaymentBloc>(
      () => _i681.PaymentBloc(gh<_i948.PaymentRepository>()),
    );
    gh.factory<_i105.RegisterBloc>(
      () => _i105.RegisterBloc(
        registerRepository: gh<_i380.RegisterRepository>(),
      ),
    );
    gh.factory<_i589.BookingTicketBloc>(
      () => _i589.BookingTicketBloc(
        webSocketService: gh<_i555.WebSocketService>(),
        bookingTicketRepo: gh<_i627.BookingTicketRepository>(),
      ),
    );
    gh.factory<_i1015.LoginBloc>(
      () => _i1015.LoginBloc(
        authService: gh<_i745.AuthService>(),
        loginRepository: gh<_i858.LoginRepository>(),
        biometricService: gh<_i374.BiometricService>(),
        authenStorage: gh<_i943.AuthenStorage>(),
      ),
    );
    gh.factory<_i17.MyBookingBloc>(
      () => _i17.MyBookingBloc(myBookingRepo: gh<_i973.MyBookingRepository>()),
    );
    gh.factory<_i805.ForgotPasswordBloc>(
      () => _i805.ForgotPasswordBloc(
        forgotPasswordRepo: gh<_i6.ForgotPasswordRepository>(),
      ),
    );
    return this;
  }
}

class _$StorageModule extends _i148.StorageModule {}

class _$LocalAuthenticationModule extends _i180.LocalAuthenticationModule {}
