import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/enum/payment_method.dart';
import 'package:vexeviet/features/customer-flow/payment/domain/enum/payment_status.dart';

part 'payment_detail_response.g.dart';

@JsonSerializable()
class PaymentDetailResponse extends Equatable {
  final int bookingId;
  final String bookingCode;
  final int amount;
  final PaymentStatus status;
  final PaymentMethod paymentMethod;
  final String transactionId;
  final String providerTransactionId;
  final DateTime? paidAt;
  final DateTime? refundedAt;

  const PaymentDetailResponse({
    required this.bookingId,
    required this.bookingCode,
    required this.amount,
    required this.status,
    required this.paymentMethod,
    required this.transactionId,
    required this.providerTransactionId,
    this.paidAt,
    this.refundedAt,
  });

  factory PaymentDetailResponse.fromJson(Map<String, dynamic> json) =>
      _$PaymentDetailResponseFromJson(json);

  Map<String, dynamic> toJson() => _$PaymentDetailResponseToJson(this);

  PaymentDetailResponse copyWith({
    int? bookingId,
    String? bookingCode,
    int? amount,
    PaymentStatus? status,
    PaymentMethod? paymentMethod,
    String? transactionId,
    String? providerTransactionId,
    DateTime? paidAt,
    DateTime? refundedAt,
  }) {
    return PaymentDetailResponse(
      bookingId: bookingId ?? this.bookingId,
      bookingCode: bookingCode ?? this.bookingCode,
      amount: amount ?? this.amount,
      status: status ?? this.status,
      paymentMethod: paymentMethod ?? this.paymentMethod,
      transactionId: transactionId ?? this.transactionId,
      providerTransactionId:
          providerTransactionId ?? this.providerTransactionId,
      paidAt: paidAt ?? this.paidAt,
      refundedAt: refundedAt ?? this.refundedAt,
    );
  }

  static const empty = PaymentDetailResponse(
    bookingId: 0,
    bookingCode: '',
    amount: 0,
    status: PaymentStatus.pending,
    paymentMethod: PaymentMethod.vnPay,
    transactionId: '',
    providerTransactionId: '',
    paidAt: null,
    refundedAt: null,
  );

  @override
  List<Object?> get props => [
        bookingId,
        bookingCode,
        amount,
        status,
        paymentMethod,
        transactionId,
        providerTransactionId,
        paidAt,
        refundedAt,
      ];
}
