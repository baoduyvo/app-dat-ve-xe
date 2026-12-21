import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'cancellation_fee_response.g.dart';

@JsonSerializable()
class CancellationFeeResponse extends Equatable {
  final double totalAmount;
  final double cancellationFee;
  final double refundAmount;

  const CancellationFeeResponse({
    required this.totalAmount,
    required this.cancellationFee,
    required this.refundAmount,
  });

  factory CancellationFeeResponse.fromJson(Map<String, dynamic> json) =>
      _$CancellationFeeResponseFromJson(json);

  Map<String, dynamic> toJson() => _$CancellationFeeResponseToJson(this);

  static const empty = CancellationFeeResponse(
    totalAmount: 0,
    cancellationFee: 0,
    refundAmount: 0,
  );

  @override
  List<Object?> get props => [totalAmount, cancellationFee, refundAmount];
}