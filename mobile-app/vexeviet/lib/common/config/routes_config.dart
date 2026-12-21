import 'package:flutter/material.dart';
import 'package:flutter_bloc/flutter_bloc.dart';
import 'package:vexeviet/common/constants/app_router.dart';
import 'package:vexeviet/common/di/injector.dart';
import 'package:vexeviet/common/enums/user_role.dart';
import 'package:vexeviet/common/models/shared/user_auth_response.dart';
import 'package:vexeviet/features/admin-flow/bookings/admin_booking_detail_screen.dart';
import 'package:vexeviet/features/admin-flow/operators/admin_operator_form_screen.dart';
import 'package:vexeviet/features/admin-flow/routes/admin_route_form_screen.dart';
import 'package:vexeviet/features/admin-flow/users/admin_user_form_screen.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/booking_status.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/pickup_dropoff_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/trip_search_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_search_response.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/booking-ticket/booking_ticket_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/blocs/home-client/home_client_bloc.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/view/booking/booking_confirm_screen.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/view/trip/trip_pickup_dropoff_screen.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/my_booking_filter_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/bloc/my_booking_bloc.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/presentation/view/my_booking_detail_screen.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/view/trip/trip_detail_screen.dart';
import 'package:vexeviet/features/customer-flow/home/presentation/view/trip/trip_search_screen.dart';
import 'package:vexeviet/features/customer-flow/payment/presentation/bloc/payment_bloc.dart';
import 'package:vexeviet/features/customer-flow/payment/presentation/view/payment_detail_screen.dart';
import 'package:vexeviet/features/customer-flow/profile/presentation/bloc/customer_profile_bloc.dart';
import 'package:vexeviet/features/navigation-flow/main_navigation_screen.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/presentation/view/reset_password_screen.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/presentation/view/verify_reset_password_screen.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/presentation/bloc/register_bloc.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/presentation/view/verify_email_screen.dart';
import 'package:vexeviet/features/onboarding-auth-flow/splash/splash_screen.dart';
import 'package:vexeviet/features/onboarding-auth-flow/onboarding/onboarding_screen.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/presentation/bloc/login_bloc.dart';
import 'package:vexeviet/features/onboarding-auth-flow/login/presentation/view/login_screen.dart';
import 'package:vexeviet/features/onboarding-auth-flow/register/presentation/view/register_screen.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/presentation/bloc/forgot_password_bloc.dart';
import 'package:vexeviet/features/onboarding-auth-flow/forgot-password/presentation/view/forgot_password_screen.dart';
import 'package:vexeviet/features/operator-flow/booking/operator_trip_booking_screen.dart';
import 'package:vexeviet/features/operator-flow/trip/operator_trip_detail_screen.dart';
import 'package:vexeviet/features/operator-flow/trip/operator_trip_form_screen.dart';
import 'package:vexeviet/features/operator-flow/vehicles/operator_vehicle_form_screen.dart';
import 'package:vexeviet/features/shared-flow/setting/biometric_setting_screen.dart';
import 'package:vexeviet/features/shared-flow/setting/change_password_screen.dart';
import 'package:vexeviet/features/shared-flow/setting/edit_profile_screen.dart';
import 'package:vexeviet/features/shared-flow/setting/update_avatar_screen.dart';

class RoutesConfig {
  static Route<dynamic>? onGenerateRoute(RouteSettings settings) {
    // handle deeplink
    final deepLinkRoute = _handlePaymentDeepLink(settings);
    if (deepLinkRoute != null) return deepLinkRoute;

    // handle normal route
    switch (settings.name) {
      case AppRouter.splash:
        return _buildRoute(const SplashScreen(), settings);

      case AppRouter.onboarding:
        return _buildRoute(const OnboardingScreen(), settings);

      case AppRouter.login:
        return _buildRouteWithBloc(
          create: (_) => getIt<LoginBloc>(),
          child: const LoginScreen(),
          settings: settings,
        );

      case AppRouter.register:
        return _buildRouteWithBloc(
          create: (_) => getIt<RegisterBloc>(),
          child: const RegisterScreen(),
          settings: settings,
        );

      case AppRouter.verifyEmail:
        final args = settings.arguments as String;

        return _buildRouteWithBloc<RegisterBloc>(
          create: (_) => getIt<RegisterBloc>(),
          child: VerifyEmailScreen(email: args),
          settings: settings,
        );

      case AppRouter.forgotPassword:
        return _buildRouteWithBloc<ForgotPasswordBloc>(
          create: (__) => getIt<ForgotPasswordBloc>(),
          child: const ForgotPasswordScreen(),
          settings: settings,
        );

      case AppRouter.verifyResetPassword:
        final args = settings.arguments as String;

        return _buildRouteWithBloc<ForgotPasswordBloc>(
          create: (_) => getIt<ForgotPasswordBloc>(),
          child: VerifyForgotPasswordScreen(email: args),
          settings: settings,
        );

      case AppRouter.resetPassword:
        final args = settings.arguments as String;

        return _buildRouteWithBloc<ForgotPasswordBloc>(
          create: (_) => getIt<ForgotPasswordBloc>(),
          child: ResetPasswordScreen(resetToken: args),
          settings: settings,
        );

      case AppRouter.mainNavigation:
        final args = settings.arguments as UserRole?;
        final role = args;

        final homeClientBloc = getIt<HomeClientBloc>()
          ..add(const GetPopularRoutesEvent(limit: 5));
        final bookingBloc = getIt<BookingTicketBloc>();
        final myBookingBloc = getIt<MyBookingBloc>()
          ..add(
            GetMyBookingsEvent(
              MyBookingFilterRequest.forTab(BookingStatus.confirmed),
            ),
          );
        final profileBloc = getIt<CustomerProfileBloc>()
          ..add(const GetProfileEvent());

        return _buildRoute(
          MultiBlocProvider(
            providers: [
              BlocProvider.value(value: homeClientBloc),
              BlocProvider.value(value: bookingBloc),
              BlocProvider.value(value: myBookingBloc),
              BlocProvider.value(value: profileBloc),
            ],
            child: MainNavigationScreen(role: role),
          ),
          settings,
        );

      case AppRouter.tripSearch:
        final args = settings.arguments as TripSearchRequest;
        return _buildRouteWithBloc(
          create: (_) => getIt<BookingTicketBloc>(),
          child: TripSearchScreen(request: args),
          settings: settings,
        );

      case AppRouter.tripDetail:
        final args = settings.arguments as TripSearchResponse;
        return _buildRouteWithBloc(
          create: (_) => getIt<BookingTicketBloc>(),
          child: TripDetailScreen(trip: args),
          settings: settings,
        );

      case AppRouter.tripPickupDropoff:
        final args = settings.arguments as Map<String, dynamic>;
        return _buildRouteWithBloc(
          create: (_) => getIt<BookingTicketBloc>(),
          child: TripPickupDropoffScreen(
            trip: args['trip'] as TripSearchResponse,
            selectedSeats: args['selectedSeats'] as List<String>,
            totalPrice: args['totalPrice'] as double,
          ),
          settings: settings,
        );

      case AppRouter.bookingConfirm:
        final args = settings.arguments as Map<String, dynamic>;
        return _buildRouteWithBloc(
          create: (_) => getIt<BookingTicketBloc>(),
          child: BookingConfirmScreen(
            trip: args['trip'] as TripSearchResponse,
            selectedSeats: args['selectedSeats'] as List<String>,
            totalPrice: args['totalPrice'] as double,
            pickup: args['pickup'] as PickupDropoffResponse,
            dropoff: args['dropoff'] as PickupDropoffResponse,
          ),
          settings: settings,
        );

      case AppRouter.paymentDetail:
        final args = settings.arguments as int;
        final bookingId = args;

        return _buildRoute(
          MultiBlocProvider(
            providers: [
              BlocProvider(create: (context) => getIt<BookingTicketBloc>()),
              BlocProvider(create: (context) => getIt<PaymentBloc>()),
            ],
            child: PaymentDetailScreen(bookingId: bookingId),
          ),
          settings,
        );

      case AppRouter.myBookingDetail:
        final args = settings.arguments as int;
        final bookingId = args;

        return _buildRouteWithBloc(
          create: (_) => getIt<MyBookingBloc>(),
          child: MyBookingDetailScreen(bookingId: bookingId),
          settings: settings,
        );

      case AppRouter.editProfile:
        final args = settings.arguments as UserAuthResponse;

        return _buildRouteWithBloc(
          create: (_) => getIt<CustomerProfileBloc>(),
          child: EditProfileScreen(profile: args),
          settings: settings,
        );

      case AppRouter.updateAvatar:
        final args = settings.arguments as UserAuthResponse;

        return _buildRouteWithBloc(
          create: (_) => getIt<CustomerProfileBloc>(),
          child: UpdateAvatarScreen(profile: args),
          settings: settings,
        );

      case AppRouter.changePassword:
        return _buildRouteWithBloc(
          create: (_) => getIt<CustomerProfileBloc>(),
          child: const ChangePasswordScreen(),
          settings: settings,
        );

      case AppRouter.operatorTripDetail:
        final args = settings.arguments as Map<String, dynamic>;
        return _buildRoute(
          OperatorTripDetailScreen(
            tripId: args['tripId'],
            routeTitle: args['routeTitle'],
          ),
          settings,
        );

      case AppRouter.biometricSetting:
        return _buildRoute(const BiometricSettingScreen(), settings);

      case AppRouter.operatorTripBooking:
        final args = settings.arguments as Map<String, dynamic>;
        return _buildRoute(
          OperatorTripBookingScreen(
            tripId: args['tripId'],
            routeTitle: args['routeTitle'],
          ),
          settings,
        );

      case AppRouter.operatorTripForm:
        final args = settings.arguments as Map<String, dynamic>?;
        return _buildRoute(
          OperatorTripFormScreen(existingTrip: args),
          settings,
        );

      case AppRouter.operatorVehicleForm:
        final args = settings.arguments as Map<String, dynamic>?;
        return _buildRoute(
          OperatorVehicleFormScreen(existingVehicle: args),
          settings,
        );

      case AppRouter.adminUserForm:
        final args = settings.arguments as Map<String, dynamic>?;
        return _buildRoute(AdminUserFormScreen(user: args), settings);

      case AppRouter.adminOperatorForm:
        final args = settings.arguments as Map<String, dynamic>?;
        return _buildRoute(
          AdminOperatorFormScreen(operatorData: args),
          settings,
        );

      case AppRouter.adminRouteForm:
        final args = settings.arguments as Map<String, dynamic>?;
        return _buildRoute(AdminRouteFormScreen(routeData: args), settings);

      case AppRouter.adminBookingDetail:
        final args = settings.arguments as Map<String, dynamic>;
        return _buildRoute(AdminBookingDetailScreen(booking: args), settings);

      default:
        return _errorRoute(settings);
    }
  }

  // --- Helpers ---
  static MaterialPageRoute _buildRoute(Widget child, RouteSettings settings) {
    return MaterialPageRoute(builder: (_) => child, settings: settings);
  }

  static MaterialPageRoute
  _buildRouteWithBloc<T extends StateStreamableSource<Object?>>({
    required T Function(BuildContext) create,
    required Widget child,
    required RouteSettings settings,
  }) {
    return MaterialPageRoute(
      builder: (_) => BlocProvider(create: create, child: child),
      settings: settings,
    );
  }

  static Route<dynamic> _errorRoute(RouteSettings settings) {
    return MaterialPageRoute(
      builder: (_) => Scaffold(
        appBar: AppBar(title: const Text('404')),
        body: Center(child: Text('No route found for ${settings.name}')),
      ),
      settings: settings,
    );
  }

  static Route<dynamic>? _handlePaymentDeepLink(RouteSettings settings) {
    final uri = Uri.parse(settings.name!);
    if (uri.path != AppRouter.paymentDetail) return null;

    final bookingIdStr = uri.queryParameters['bookingId'];
    if (bookingIdStr == null) return null;

    final bookingId = int.parse(bookingIdStr);

    return _buildRoute(
      MultiBlocProvider(
        providers: [
          BlocProvider(create: (context) => getIt<MyBookingBloc>()),
          BlocProvider(create: (context) => getIt<PaymentBloc>()),
        ],
        child: PaymentDetailScreen(bookingId: bookingId),
      ),
      settings,
    );
  }
}
