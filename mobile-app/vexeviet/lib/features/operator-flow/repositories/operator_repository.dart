import 'dart:io';

import '../models/operator_booking.dart';
import '../models/operator_booking_detail.dart';
import '../models/operator_dashboard_stats.dart';
import '../models/operator_profile.dart';
import '../models/request/operator_register_request.dart';
import '../models/request/operator_update_profile_request.dart';
import '../models/request/operator_vehicle_payload.dart';
import '../models/response/operator_bookings_page_response.dart';
import '../models/response/operator_register_response.dart';
import '../models/response/operator_routes_response.dart';
import '../models/operator_trip_detail.dart';
import '../models/request/operator_trip_payload.dart';
import '../models/response/operator_trips_response.dart';
import '../models/operator_vehicle_detail.dart';
import '../models/operator_vehicle_seat.dart';
import '../models/response/operator_vehicles_response.dart';
import '../models/vehicle_option.dart';

abstract class OperatorRepository {
  Future<OperatorDashboardStats> getDashboard();

  Future<OperatorTripsResponse> getTrips();

  Future<OperatorVehiclesResponse> getVehicles();

  Future<OperatorRoutesResponse> getRoutes({int page = 0, int size = 10});

  Future<OperatorRegisterResponse> registerOperator({
    required OperatorRegisterRequest request,
    required File file,
  });

  // ================= Trips CRUD =================
  Future<OperatorTripDetail> getTripDetail(int id);

  /// Create trip (backend: POST /api/v1/trips)
  Future<OperatorTripDetail> createTrip({
    required OperatorTripPayload payload,
  });

  Future<OperatorTripDetail> updateTrip({
    required int id,
    required OperatorTripPayload payload,
  });

  Future<void> deleteTrip(int id);

  // ================= Vehicles CRUD =================
  Future<OperatorVehicleDetail> createVehicle({
    required OperatorVehiclePayload payload,
  });

  Future<OperatorVehicleDetail> getVehicleDetail(int id);

  Future<OperatorVehicleDetail> updateVehicle({
    required int id,
    required OperatorVehiclePayload payload,
  });

  /// Delete vehicle (backend: DELETE /api/v1/vehicles/{id}) - soft delete
  Future<void> deleteVehicle(int id);

  Future<List<VehicleOption>> getVehicleOptions();

  /// Get seats (backend: GET /api/v1/vehicles/{id}/seats)
  Future<List<OperatorVehicleSeat>> getVehicleSeats(int vehicleId);

  // ================= Bookings (Operator) =================
  /// GET /api/v1/operator/bookings (Page)
  Future<OperatorBookingsPageResponse> getOperatorBookings({
    String? status,
    String? searchKeyword,
    DateTime? fromDate,
    DateTime? toDate,
    int page = 0,
    int size = 10,
  });

  /// GET /api/v1/operator/bookings/{bookingId}
  Future<OperatorBookingDetail> getOperatorBookingDetail(int bookingId);

  /// GET /api/v1/operator/bookings/trip/{tripId}
  Future<List<OperatorBooking>> getOperatorBookingsByTrip(int tripId);

  // ================= Profile (Operator) =================
  Future<OperatorProfile> getOperatorProfile();

  Future<OperatorProfile> updateOperatorProfile(
      OperatorUpdateProfileRequest req,
      );

  Future<OperatorProfile> updateOperatorLogo({required File file});
}

