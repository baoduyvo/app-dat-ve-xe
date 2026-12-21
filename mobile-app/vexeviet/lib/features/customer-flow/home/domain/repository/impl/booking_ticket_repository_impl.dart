import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';
import 'package:injectable/injectable.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/booking_create_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/hold_seats_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/promotion_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/validate_promotion_response.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/request/payment_create_url_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/booking_create_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/hold_seats_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/pickup_dropoff_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/search_location_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/request/trip_search_request.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_search_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/model/response/trip_seats_response.dart';
import 'package:vexeviet/features/customer-flow/home/domain/repository/booking_ticket_repository.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/response/payment_create_url_response.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/response/payment_detail_response.dart';

@Injectable(as: BookingTicketRepository)
class BookingTicketRepositoryImpl extends BookingTicketRepository {
  final BaseApiClient baseApiClient;

  BookingTicketRepositoryImpl({required this.baseApiClient});

  @override
  Future<List<SearchLocationResponse>> getFromProvinces({
    String keyword = '',
  }) async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.fromProvinces,
        queryParameters: {'keyword': keyword},
      );

      LoggerHelper.info('getFromProvinces response: ${response.data}');
      final dataResponse = response.data['data'] as List;

      return dataResponse
          .map<SearchLocationResponse>(
            (e) => SearchLocationResponse.fromJson(e),
          )
          .toList();
    } catch (e) {
      LoggerHelper.error('Failed to getFromProvinces: $e');
      throw Exception(e);
    }
  }

  @override
  Future<List<SearchLocationResponse>> getToProvinces({
    String keyword = '',
  }) async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.toProvinces,
        queryParameters: {'keyword': keyword},
      );

      LoggerHelper.info('getToProvinces response: ${response.data}');
      final dataResponse = response.data['data'] as List;

      return dataResponse
          .map<SearchLocationResponse>(
            (e) => SearchLocationResponse.fromJson(e),
          )
          .toList();
    } catch (e) {
      LoggerHelper.error('Failed to getToProvinces: $e');
      throw Exception(e);
    }
  }

  @override
  Future<List<TripSearchResponse>> searchTrips(
    TripSearchRequest request,
  ) async {
    try {
      final response = await baseApiClient.post(
        AppEndpoint.searchTrips,
        data: request.toJson(),
      );

      LoggerHelper.info('searchTrips response: ${response.data}');
      final dataResponse = response.data['data'] as List;

      return dataResponse
          .map<TripSearchResponse>((e) => TripSearchResponse.fromJson(e))
          .toList();
    } catch (e) {
      LoggerHelper.error('Failed to searchTrips: $e');
      throw Exception(e);
    }
  }

  @override
  Future<TripSeatsResponse> getSeatsByTrip(int tripId) async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.bookingSeats(tripId),
      );

      LoggerHelper.info('getSeatsByTrip response: ${response.data}');
      final dataResponse = response.data['data'];

      return TripSeatsResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to getSeatsByTrip: $e');
      throw Exception(e);
    }
  }

  @override
  Future<HoldSeatsResponse> holdSeats(HoldSeatsRequest request) async {
    try {
      final response = await baseApiClient.post(
        AppEndpoint.holdSeats,
        queryParameters: {
          'tripId': request.tripId,
          'seatNumbers': request.seatNumbers,
        },
      );

      LoggerHelper.info('holdSeats response: ${response.data}');
      final dataResponse = response.data['data'];

      return HoldSeatsResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to holdSeats: $e');
      throw Exception(e);
    }
  }

  @override
Future<void> releaseSeats(int tripId, List<String> seatNumbers) async {
  try {
    await baseApiClient.post(
      AppEndpoint.releaseSeats,
      queryParameters: {
        'tripId': tripId,
        'seatNumbers': seatNumbers,
      },
    );

    LoggerHelper.info('Released seats: $seatNumbers');
  } catch (e) {
    LoggerHelper.error('Failed to release seats: $e');
    throw Exception(e);
  }
}

  @override
  Future<List<PickupDropoffResponse>> getPickupPoints(int tripId) async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.bookingPickUps(tripId),
      );

      LoggerHelper.info('getPickupPoints response: ${response.data}');
      final dataResponse = response.data['data'] as List;

      return dataResponse
          .map<PickupDropoffResponse>((e) => PickupDropoffResponse.fromJson(e))
          .toList();
    } catch (e) {
      LoggerHelper.error('Failed to getPickupPoints: $e');
      throw Exception(e);
    }
  }

  @override
  Future<List<PickupDropoffResponse>> getDropoffPoints(int tripId) async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.bookingDropOffs(tripId),
      );

      LoggerHelper.info('getDropoffPoints response: ${response.data}');
      final dataResponse = response.data['data'] as List;

      return dataResponse
          .map<PickupDropoffResponse>((e) => PickupDropoffResponse.fromJson(e))
          .toList();
    } catch (e) {
      LoggerHelper.error('Failed to getDropoffPoints: $e');
      throw Exception(e);
    }
  }

  @override
  Future<List<PromotionResponse>> getActivePromotions() async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.activePromotions,
      );

      LoggerHelper.info('getActivePromotions response: ${response.data}');
      final dataResponse = response.data['data'] as List;

      return dataResponse
          .map<PromotionResponse>((e) => PromotionResponse.fromJson(e))
          .toList();
    } catch (e) {
      LoggerHelper.error('Failed to getActivePromotions: $e');
      throw Exception(e);
    }
  }

  @override
  Future<ValidatePromotionResponse> validatePromotion(
    String code,
    int tripId,
    double subtotal,
  ) async {
    try {
      final response = await baseApiClient.post(
        AppEndpoint.validatePromotion,
        data: {
          'code': code,
          'tripId': tripId,
          'subtotal': subtotal,
        },
      );

      LoggerHelper.info('validatePromotion response: ${response.data}');
      final dataResponse = response.data['data'];

      return ValidatePromotionResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to validatePromotion: $e');
      throw Exception(e);
    }
  }

  @override
  Future<BookingCreateResponse> createBooking(
    BookingCreateRequest request,
  ) async {
    try {
      final response = await baseApiClient.post(
        AppEndpoint.createBooking,
        data: request.toJson(),
      );

      LoggerHelper.info('createBooking response: ${response.data}');
      final dataResponse = response.data['data'];

      return BookingCreateResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to createBooking: $e');
      throw Exception(e);
    }
  }

  @override
  Future<BookingCreateResponse> cancelBooking(int id) async {
    try {
      final response = await baseApiClient.delete(
        AppEndpoint.cancelBooking(id),
      );

      LoggerHelper.info('cancelBooking response: ${response.data}');
      final dataResponse = response.data['data'];

      return BookingCreateResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to cancelBooking: $e');
      throw Exception(e);
    }
  }

  @override
  Future<PaymentCreateUrlResponse> createPaymentUrl(
    PaymentCreateUrlRequest request,
  ) async {
    try {
      final response = await baseApiClient.post(
        AppEndpoint.createPaymentUrl,
        data: request.toJson(),
      );

      LoggerHelper.info('createPaymentUrl response: ${response.data}');
      final dataResponse = response.data['data'];

      return PaymentCreateUrlResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to createPaymentUrl: $e');
      throw Exception(e);
    }
  }

  @override
  Future<PaymentDetailResponse> getPaymentDetail(int bookingId) async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.paymentDetailByBookingId(bookingId),
      );

      LoggerHelper.info('getPaymentDetail response: ${response.data}');
      final dataResponse = response.data['data'];

      return PaymentDetailResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to getPaymentDetail: $e');
      throw Exception(e);
    }
  }
}
