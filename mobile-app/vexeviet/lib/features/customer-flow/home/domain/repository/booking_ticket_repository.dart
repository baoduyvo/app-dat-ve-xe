import 'package:vexeviet/features/customer-flow/home/domain/model/request/booking_create_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/booking_create_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/pickup_dropoff_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/promotion_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/search_location_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/trip_search_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_search_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_seats_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/hold_seats_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/hold_seats_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/validate_promotion_response.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/request/payment_create_url_request.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/response/payment_create_url_response.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/response/payment_detail_response.dart';

abstract class BookingTicketRepository {
  Future<List<SearchLocationResponse>> getFromProvinces({String keyword = ''});

  Future<List<SearchLocationResponse>> getToProvinces({String keyword = ''});

  Future<List<TripSearchResponse>> searchTrips(TripSearchRequest request);

  Future<TripSeatsResponse> getSeatsByTrip(int tripId);

  Future<HoldSeatsResponse> holdSeats(HoldSeatsRequest request);

  Future<void> releaseSeats(int tripId, List<String> seatNumbers);

  Future<List<PickupDropoffResponse>> getPickupPoints(int tripId);

  Future<List<PickupDropoffResponse>> getDropoffPoints(int tripId);

  Future<List<PromotionResponse>> getActivePromotions();

  Future<ValidatePromotionResponse> validatePromotion(
    String code,
    int tripId,
    double subtotal,
  );

  Future<BookingCreateResponse> createBooking(BookingCreateRequest request);

  Future<BookingCreateResponse> cancelBooking(int id);

  Future<PaymentCreateUrlResponse> createPaymentUrl(
    PaymentCreateUrlRequest request,
  );

  Future<PaymentDetailResponse> getPaymentDetail(int bookingId);
}
