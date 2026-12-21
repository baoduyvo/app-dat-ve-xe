import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/cancel_booking_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/cancel_booking_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/cancellation_fee_response.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/request/my_booking_filter_request.dart';
import 'package:vexeviet/features/customer-flow/my-bookings/domain/model/response/my_booking_response.dart';

abstract class MyBookingRepository {
  Future<List<MyBookingResponse>> getMyBookingsWithFilter(
    MyBookingFilterRequest request,
  );

  Future<MyBookingResponse> getMyBookingDetail(int bookingId);

  Future<CancelBookingResponse> cancelMyBooking(
    int bookingId,
    CancelBookingRequest request,
  );

  Future<CancellationFeeResponse> calculateCancellationFee(int bookingId);
}
