import 'dart:io';

import 'package:dio/dio.dart';
import 'package:easy_localization/easy_localization.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';

import '../models/operator_dashboard_stats.dart';
import '../models/operator_profile.dart';
import '../models/request/operator_update_profile_request.dart';
import '../models/response/operator_bookings_page_response.dart';
import '../models/operator_booking_detail.dart';
import '../models/operator_booking.dart';
import '../models/request/operator_register_request.dart';
import '../models/request/operator_vehicle_payload.dart';
import '../models/response/operator_register_response.dart';
import '../models/response/operator_routes_response.dart';
import '../models/operator_trip_detail.dart';
import '../models/request/operator_trip_payload.dart';
import '../models/operator_vehicle_detail.dart';
import '../models/operator_vehicle_seat.dart';
import '../models/response/operator_trips_response.dart';
import '../models/response/operator_vehicles_response.dart';
import '../models/vehicle_option.dart';
import 'operator_repository.dart';

@LazySingleton(as: OperatorRepository)
class OperatorRepositoryImpl implements OperatorRepository {
  final BaseApiClient _api;

  OperatorRepositoryImpl(this._api);

  Map<String, dynamic> _unwrapData(Response response) {
    final raw = response.data;
    if (raw is Map<String, dynamic>) {
      final data = raw['data'];
      if (data is Map<String, dynamic>) return data;
      if (data is List) return {'data': data};
    }
    return <String, dynamic>{};
  }

  @override
  Future<OperatorDashboardStats> getDashboard() async {
    final res = await _api.get(AppEndpoint.operatorDashboard);
    return OperatorDashboardStats.fromJson(_unwrapData(res));
  }

  @override
  Future<OperatorTripsResponse> getTrips() async {
    final res = await _api.get(AppEndpoint.operatorTrips);
    return OperatorTripsResponse.fromJson(_unwrapData(res));
  }

  @override
  Future<OperatorTripDetail> getTripDetail(int id) async {
    final res = await _api.get(AppEndpoint.tripDetail(id));
    return OperatorTripDetail.fromJson(_unwrapData(res));
  }

  @override
  Future<OperatorTripDetail> createTrip({
    required OperatorTripPayload payload,
  }) async {
    final res = await _api.post(
      AppEndpoint.trips,
      data: payload.toJson(),
    );
    return OperatorTripDetail.fromJson(_unwrapData(res));
  }

  @override
  Future<OperatorTripDetail> updateTrip({
    required int id,
    required OperatorTripPayload payload,
  }) async {
    final res = await _api.put(
      AppEndpoint.tripDetail(id),
      data: payload.toJson(),
    );
    return OperatorTripDetail.fromJson(_unwrapData(res));
  }

  @override
  Future<void> deleteTrip(int id) async {
    await _api.delete(AppEndpoint.tripDetail(id));
  }

  @override
  Future<OperatorVehiclesResponse> getVehicles() async {
    final res = await _api.get(AppEndpoint.operatorVehicles);
    return OperatorVehiclesResponse.fromJson(_unwrapData(res));
  }

  @override
  Future<OperatorRoutesResponse> getRoutes({int page = 0, int size = 10}) async {
    final res = await _api.get(
      AppEndpoint.operatorRoutes,
      queryParameters: {'page': page, 'size': size},
    );
    return OperatorRoutesResponse.fromJson(_unwrapData(res));
  }

  @override
  Future<OperatorRegisterResponse> registerOperator({
    required OperatorRegisterRequest request,
    required File file,
  }) async {
    final formData = FormData.fromMap({
      'file': await MultipartFile.fromFile(
        file.path,
        filename: file.uri.pathSegments.isNotEmpty
            ? file.uri.pathSegments.last
            : 'upload.jpg',
      ),
    });

    final res = await _api.post(
      AppEndpoint.operatorRegister,
      data: formData,
      queryParameters: request.toQueryParameters(),
      options: Options(contentType: 'multipart/form-data'),
    );

    return OperatorRegisterResponse.fromJson(_unwrapData(res));
  }

  // ================= Vehicles CRUD =================
  @override
  Future<OperatorVehicleDetail> createVehicle({
    required OperatorVehiclePayload payload,
  }) async {
    final res = await _api.post(
      AppEndpoint.vehicles,
      data: payload.toJson(includeOptionId: true),
    );
    return OperatorVehicleDetail.fromJson(_unwrapData(res));
  }

  @override
  Future<OperatorVehicleDetail> getVehicleDetail(int id) async {
    final res = await _api.get(AppEndpoint.vehicleDetail(id));
    return OperatorVehicleDetail.fromJson(_unwrapData(res));
  }

  @override
  Future<OperatorVehicleDetail> updateVehicle({
    required int id,
    required OperatorVehiclePayload payload,
  }) async {
    final res = await _api.put(
      AppEndpoint.vehicleDetail(id),
      data: payload.toJson(),
    );
    return OperatorVehicleDetail.fromJson(_unwrapData(res));
  }

  @override
  Future<void> deleteVehicle(int id) async {
    await _api.delete(AppEndpoint.vehicleDetail(id));
  }

  @override
  Future<List<VehicleOption>> getVehicleOptions() async {
    final res = await _api.get(AppEndpoint.vehicleOptions);
    final raw = _unwrapData(res);

    final dynamic maybeList = raw['data'] ?? raw;
    final list = maybeList is List ? maybeList : <dynamic>[];

    return list
        .whereType<Map<String, dynamic>>()
        .map((e) => VehicleOption.fromJson(e))
        .toList();
  }

  // ================= Bookings (Operator) =================
  static const String _operatorBookingsPath = '/api/v1/operator/bookings';

  @override
  Future<OperatorBookingsPageResponse> getOperatorBookings({
    String? status,
    String? searchKeyword,
    DateTime? fromDate,
    DateTime? toDate,
    int page = 0,
    int size = 10,
  }) async {
    // Backend của bạn: page bắt đầu từ 1
    final query = <String, dynamic>{
      'page': page + 1, // ✅ FIX page index
      'size': size,
    };

    final st = status?.trim();
    if (st != null && st.isNotEmpty && st.toUpperCase() != 'ALL') {
      query['status'] = st;
    }

    final kw = searchKeyword?.trim();
    if (kw != null && kw.isNotEmpty) {
      query['keyword'] = kw; // ✅ FIX param name
    }

    // Swagger dùng yyyy-MM-dd
    final df = DateFormat('yyyy-MM-dd');
    if (fromDate != null) {
      query['fromDate'] = df.format(fromDate);
    }
    if (toDate != null) {
      query['toDate'] = df.format(toDate);
    }

    final res = await _api.get(
      '/api/v1/operator/bookings',
      queryParameters: query,
    );

    // ✅ Parse theo swagger: response có pagination + data
    final raw = res.data;
    if (raw is Map<String, dynamic>) {
      return OperatorBookingsPageResponse.fromJson(raw);
    }

    return const OperatorBookingsPageResponse(
      content: [],
      pageNumber: 1,
      pageSize: 10,
      totalPages: 0,
      totalElements: 0,
      last: true,
    );
  }




  @override
  Future<OperatorBookingDetail> getOperatorBookingDetail(int bookingId) async {
    final res = await _api.get('$_operatorBookingsPath/$bookingId');
    final data = _unwrapData(res);
    return OperatorBookingDetail.fromJson(data);
  }

  @override
  Future<List<OperatorBooking>> getOperatorBookingsByTrip(int tripId) async {
    final res = await _api.get('$_operatorBookingsPath/trip/$tripId');
    final raw = res.data;
    dynamic data = raw;
    if (raw is Map<String, dynamic> && raw['data'] != null) {
      data = raw['data'];
    }
    final list = data is List ? data : <dynamic>[];
    return list
        .whereType<Map>()
        .map((e) => OperatorBooking.fromJson(Map<String, dynamic>.from(e)))
        .toList();
  }

  @override
  Future<List<OperatorVehicleSeat>> getVehicleSeats(int vehicleId) async {
    final res = await _api.get(AppEndpoint.vehicleSeats(vehicleId));

    final raw = res.data;
    dynamic data = raw;

    if (raw is Map<String, dynamic> && raw['data'] != null) {
      data = raw['data'];
    }

    List list = [];
    if (data is List) {
      list = data;
    } else if (data is Map<String, dynamic> && data['data'] is List) {
      list = data['data'] as List;
    }

    return list.map((e) => OperatorVehicleSeat.fromJson(e)).toList();
  }

  // ================= Profile (Operator) =================
  static const String _operatorProfilePath = '/api/v1/operator/profile';
  static const String _operatorProfileLogoPath = '/api/v1/operator/profile/logo-url';

  @override
  Future<OperatorProfile> getOperatorProfile() async {
    final res = await _api.get(_operatorProfilePath);
    final data = _unwrapData(res);
    if (data.isEmpty) {
      throw Exception('Get operator profile failed: empty data');
    }
    return OperatorProfile.fromJson(data);
  }

  @override
  Future<OperatorProfile> updateOperatorProfile(
      OperatorUpdateProfileRequest payload,
      ) async {
    final res = await _api.put(
      _operatorProfilePath,
      data: payload.toJson(),
    );

    final data = _unwrapData(res);
    if (data.isEmpty) {
      throw Exception('Update operator profile failed: empty data');
    }
    return OperatorProfile.fromJson(data);
  }

  @override
  Future<OperatorProfile> updateOperatorLogo({required File file}) async {
    final formData = FormData.fromMap({
      'file': await MultipartFile.fromFile(
        file.path,
        filename: file.uri.pathSegments.isNotEmpty ? file.uri.pathSegments.last : 'upload.jpg',
      ),
    });

    final res = await _api.put(
      _operatorProfileLogoPath,
      data: formData,
      options: Options(contentType: 'multipart/form-data'),
    );

    final data = _unwrapData(res);
    if (data.isEmpty) {
      throw Exception('Update operator logo failed: empty data');
    }
    return OperatorProfile.fromJson(data);
  }
}

