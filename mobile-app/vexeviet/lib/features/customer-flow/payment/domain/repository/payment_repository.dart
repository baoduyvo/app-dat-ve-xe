import 'package:vexeviet/features/customer-flow/payment/domain/model/response/payment_detail_response.dart';

abstract class PaymentRepository {
  Future<PaymentDetailResponse> getByBookingId(int bookingId);
}
