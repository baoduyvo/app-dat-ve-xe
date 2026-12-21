import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'payment_create_url_response.g.dart';

@JsonSerializable()
class PaymentCreateUrlResponse extends Equatable {
  final double amount;
  final String bookingId;
  final String bookingInfo;
  final String url;

  const PaymentCreateUrlResponse({
    required this.amount,
    required this.bookingId,
    required this.bookingInfo,
    required this.url,
  });

  factory PaymentCreateUrlResponse.fromJson(Map<String, dynamic> json) =>
      _$PaymentCreateUrlResponseFromJson(json);

  Map<String, dynamic> toJson() => _$PaymentCreateUrlResponseToJson(this);

  PaymentCreateUrlResponse copyWith({
    double? amount,
    String? bookingId,
    String? bookingInfo,
    String? url,
  }) {
    return PaymentCreateUrlResponse(
      amount: amount ?? this.amount,
      bookingId: bookingId ?? this.bookingId,
      bookingInfo: bookingInfo ?? this.bookingInfo,
      url: url ?? this.url,
    );
  }

  static const empty = PaymentCreateUrlResponse(
    amount: 0,
    bookingId: '',
    bookingInfo: '',
    url: '',
  );

  @override
  List<Object?> get props => [amount, bookingId, bookingInfo, url];
}
