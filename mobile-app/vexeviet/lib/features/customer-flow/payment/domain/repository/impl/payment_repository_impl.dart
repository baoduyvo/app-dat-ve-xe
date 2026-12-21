import 'package:injectable/injectable.dart';
import 'package:vexeviet/common/base/base_api_client.dart';
import 'package:vexeviet/common/constants/app_endpoint.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/model/response/payment_detail_response.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/repository/payment_repository.dart';
import 'package:vexeviet/common/logger/logger_helper.dart';

@Injectable(as: PaymentRepository)
class PaymentRepositoryImpl extends PaymentRepository {
  final BaseApiClient baseApiClient;

  PaymentRepositoryImpl({required this.baseApiClient});

  @override
  Future<PaymentDetailResponse> getByBookingId(int bookingId) async {
    try {
      final response = await baseApiClient.get(
        AppEndpoint.paymentDetailByBookingId(bookingId),
      );

      LoggerHelper.info('getByBookingId response: ${response.data}');
      final dataResponse = response.data['data'];

      return PaymentDetailResponse.fromJson(dataResponse);
    } catch (e) {
      LoggerHelper.error('Failed to getByBookingId: $e');
      throw Exception(e);
    }
  }
}
