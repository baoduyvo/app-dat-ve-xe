import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/cancel_booking_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/my_booking_filter_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/cancel_booking_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/cancellation_fee_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/my_booking_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/repository/my_booking_repository.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';


@Injectable(as: MyBookingRepository)
class MyBookingRepositoryImpl extends MyBookingRepository {
  final BaseApiClient baseApiClient;

  MyBookingRepositoryImpl({required this.baseApiClient});

  @override
  Future<List<MyBookingResponse>> getMyBookingsWithFilter(
    MyBookingFilterRequest request,
  ) async {
    try {
      final response = await baseApiClient.post(
        AppEndpoint.myBookings,
        data: request.toJson(),
      );

      LoggerHelper.info('getMyBookingsWithFilter response: ${response.data}');
      
      final dataResponse = response.data['data'] as List;
      
      return dataResponse
          .map<MyBookingResponse>((e) => MyBookingResponse.fromJson(e))
          .toList();
    } catch (e) {
      LoggerHelper.error('Failed to getMyBookingsWithFilter: $e');
      throw Exception(e);
    }
  }

  @override
  Future<MyBookingResponse> getMyBookingDetail(int bookingId) async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.myBookingDetail(bookingId),
      );

      LoggerHelper.info('getMyBookingDetail response: ${response.data}');
      final dataResponse = response.data['data'];

      return MyBookingResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to getMyBookingDetail: $e');
      throw Exception(e);
    }
  }

  @override
  Future<CancelBookingResponse> cancelMyBooking(
    int bookingId,
    CancelBookingRequest request,
  ) async {
    try {
      final response = await baseApiClient.post(
        AppEndpoint.cancelMyBooking(bookingId),
        data: request.toJson(),
      );

      LoggerHelper.info('cancelMyBooking response: ${response.data}');
      final dataResponse = response.data['data'];

      return CancelBookingResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to cancelMyBooking: $e');
      throw Exception(e);
    }
  }

  @override
  Future<CancellationFeeResponse> calculateCancellationFee(
    int bookingId,
  ) async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.calculateCancellationFee(bookingId),
      );

      LoggerHelper.info('calculateCancellationFee response: ${response.data}');
      final dataResponse = response.data['data'];

      return CancellationFeeResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to calculateCancellationFee: $e');
      throw Exception(e);
    }
  }
}