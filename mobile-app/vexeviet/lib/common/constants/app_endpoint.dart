class AppEndpoint {
  // ========== AUTH ==========
  static const String register = '/api/v1/auth/register';
  static const String login = '/api/v1/auth/login';
  static const String socialLogin = '/api/v1/auth/social/login';
  static const String verifyEmail = '/api/v1/auth/verify-email';
  static const String resendVerifyEmail =
      '/api/v1/auth/resend-email-verification';
  static const String sendOtp = '/api/v1/auth/send-otp';
  static const String verifyOtp = '/api/v1/auth/verify-otp';
  static const String refreshToken = '/api/v1/auth/refresh-token';

  static const String forgotPassword = '/api/v1/auth/forgot-password';
  static const String verifyResetPassword =
      '/api/v1/auth/reset-password/verify';
  static const String resetPassword = '/api/v1/auth/reset-password';

  static const String logout = '/api/v1/auth/logout';

  // ========== ADMIN - USERS ==========
  static const String adminCreateUser = '/api/v1/admin/users';
  static const String adminListUsers = '/api/v1/admin/users';

  // ========== ADMIN - DASHBOARD ==========
  static const String adminDashboard = '/api/v1/admin/dashboard';
  static const String adminListOperators = '/api/v1/admin/operators';
  static const String adminListRoutes = '/api/v1/admin/routes';

  // ========== ADMIN - OPERATOR VERIFY ==========
  static String adminVerifyOperator(int id) =>
      '/api/v1/admin/operators/$id/verify';

  // ========== DROP OFF POINT ==========
  static String dropOffDetail(int id) => '/api/v1/drop-off-points/$id';
  static String updateDropOff(int id) => '/api/v1/drop-off-points/$id';
  static String deleteDropOff(int id) => '/api/v1/drop-off-points/$id';

  // ========== PICK UP POINT ==========
  static String pickUpDetail(int id) => '/api/v1/pick-up-points/$id';
  static String updatePickUp(int id) => '/api/v1/pick-up-points/$id';
  static String deletePickUp(int id) => '/api/v1/pick-up-points/$id';

  // ========== ROUTES ==========
  static const String routes = '/api/v1/routes';
  static String routeDetail(int id) => '/api/v1/routes/$id';
  static String routeDropOffPoints(int routeId) =>
      '/api/v1/routes/$routeId/drop-off-points';
  static String routePickUpPoints(int routeId) =>
      '/api/v1/routes/$routeId/pick-up-points';

  // ========== VEHICLES ==========
  static const String vehicles = '/api/v1/vehicles';
  static String vehicleDetail(int id) => '/api/v1/vehicles/$id';
  static const String vehicleOptions = '/api/v1/vehicles/options';
  static String vehicleSeats(int id) => '/api/v1/vehicles/$id/seats';

  // ========== OPERATOR ==========
  static const String operatorDashboard = '/api/v1/operators/dashboard';
  static const String operatorRegister = '/api/v1/operators/register';
  static const String operatorTrips = '/api/v1/operators/trips';
  static const String operatorVehicles = '/api/v1/operators/vehicles';
  static const String operatorRoutes = '/api/v1/operators/routes';

  // ========== TRIPS ==========
  static const String trips = '/api/v1/trips';
  static String tripDetail(int id) => '/api/v1/trips/$id';
  static const String bulkCreateTrips = '/api/v1/trips/bulk-create';

  // ========== CLIENT - PROFILE ==========
  static const String clientProfile = '/api/v1/client/profile';
  static const String clientUpdateAvatar = '/api/v1/client/profile/avatar';
  static const String clientChangePassword =
      '/api/v1/client/profile/change-password';

  // ========== CLIENT - MY TICKET ==========
  static const String myBookings = '/api/v1/client/my-bookings';
  static String myBookingDetail(int bookingId) =>
      '/api/v1/client/my-bookings/$bookingId';
  static String cancelMyBooking(int bookingId) =>
      '/api/v1/client/my-bookings/$bookingId/cancel';
  static String calculateCancellationFee(int bookingId) =>
      '/api/v1/client/my-bookings/$bookingId/cancellation-fee';

  // ========== CLIENT - OPERATOR MANAGEMENT ==========
  static const String clientPostVehicle = '/api/v1/client/operators/vehicles';
  static const String clientPostTrips = '/api/v1/client/operators/trips';
  static const String clientBulkTrips =
      '/api/v1/client/operators/trips/bulk-create';
  static const String clientOperatorRegister =
      '/api/v1/client/operators/register';
  static const String clientOperatorDashboard =
      '/api/v1/client/operators/dashboard';
  static const String clientOperatorBookings =
      '/api/v1/client/operators/bookings';

  // ========== BOOKING ==========
  static const String fromProvinces = '/api/v1/booking-ticket/from-provinces';
  static const String toProvinces = '/api/v1/booking-ticket/to-provinces';
  static const String searchTrips = '/api/v1/booking-ticket/trips/search';
  static String bookingSeats(int tripId) =>
      '/api/v1/booking-ticket/trips/$tripId/seats';
  static const String holdSeats = '/api/v1/booking-ticket/hold-seats';
  static const String releaseSeats = '/api/v1/booking-ticket/release-seats';
  static String bookingPickUps(int tripId) =>
      '/api/v1/booking-ticket/trips/$tripId/pick-ups';
  static String bookingDropOffs(int tripId) =>
      '/api/v1/booking-ticket/trips/$tripId/drop-offs';
  static const String createBooking = '/api/v1/booking-ticket/create';
  static String cancelBooking(int id) => '/api/v1/booking-ticket/$id/cancel';

  // ========== PROMOTION ==========
  static const String activePromotions = '/api/v1/promotions/active';
  static const String validatePromotion = '/api/v1/promotions/validate';

  // ========== PAYMENT ==========
  static const String createPaymentUrl = '/api/v1/payment/create-url';
  static String paymentDetailById(int id) => '/api/v1/payment/$id';
  static String paymentDetailByBookingId(int bookingId) =>
      '/api/v1/payment/by-booking/$bookingId';

  // ========== CLIENT - HOME ==========
  static const String homePopularRoutes = '/api/v1/client/trips/home/popular';
  static const String homeFeaturedRoutes =
      '/api/v1/client/trips/home/featured';
}
