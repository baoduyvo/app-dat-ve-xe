const String apiBasePath = "/api/v1";

class ApiEndpoints {
  static const String login = "$apiBasePath/auth/login";
  static const String register = "$apiBasePath/auth/register";
  static const String refreshToken = "$apiBasePath/auth/refresh";

  static const String searchTrips = "$apiBasePath/trips/search";
  static const String bookings = "$apiBasePath/bookings";
  static const String operators = "$apiBasePath/operators";
  static const String vehicles = "$apiBasePath/vehicles";
  static const String promotions = "$apiBasePath/promotions";
}
