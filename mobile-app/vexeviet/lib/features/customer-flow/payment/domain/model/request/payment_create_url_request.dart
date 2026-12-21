import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/enum/payment_method.dart';

part 'payment_create_url_request.g.dart';

@JsonSerializable()
class PaymentCreateUrlRequest extends Equatable {
  final double amount;
  final String bookingInfo;
  final int bookingId;
  final PaymentMethod paymentMethod;

  const PaymentCreateUrlRequest({
    required this.amount,
    required this.bookingInfo,
    required this.bookingId,
    required this.paymentMethod,
  });

  factory PaymentCreateUrlRequest.fromJson(Map<String, dynamic> json) =>
      _$PaymentCreateUrlRequestFromJson(json);

  Map<String, dynamic> toJson() => _$PaymentCreateUrlRequestToJson(this);

  PaymentCreateUrlRequest copyWith({
    double? amount,
    String? bookingInfo,
    int? bookingId,
    PaymentMethod? paymentMethod,
  }) {
    return PaymentCreateUrlRequest(
      amount: amount ?? this.amount,
      bookingInfo: bookingInfo ?? this.bookingInfo,
      bookingId: bookingId ?? this.bookingId,
      paymentMethod: paymentMethod ?? this.paymentMethod,
    );
  }

  static const empty = PaymentCreateUrlRequest(
    amount: 0,
    bookingInfo: '',
    bookingId: 0,
    paymentMethod: PaymentMethod.vnPay,
  );

  @override
  List<Object?> get props => [amount, bookingInfo, bookingId, paymentMethod];
}
