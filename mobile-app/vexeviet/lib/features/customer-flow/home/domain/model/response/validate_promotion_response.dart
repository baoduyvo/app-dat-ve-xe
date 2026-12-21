import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'validate_promotion_response.g.dart';

@JsonSerializable()
class ValidatePromotionResponse extends Equatable {
  final bool valid;
  final String? code;
  final String? description;
  final double? discountAmount;
  final double? finalAmount;
  final String message;

  const ValidatePromotionResponse({
    required this.valid,
    this.code,
    this.description,
    this.discountAmount,
    this.finalAmount,
    required this.message,
  });

  factory ValidatePromotionResponse.fromJson(Map<String, dynamic> json) =>
      _$ValidatePromotionResponseFromJson(json);

  Map<String, dynamic> toJson() => _$ValidatePromotionResponseToJson(this);

  ValidatePromotionResponse copyWith({
    bool? valid,
    String? code,
    String? description,
    double? discountAmount,
    double? finalAmount,
    String? message,
  }) {
    return ValidatePromotionResponse(
      valid: valid ?? this.valid,
      code: code ?? this.code,
      description: description ?? this.description,
      discountAmount: discountAmount ?? this.discountAmount,
      finalAmount: finalAmount ?? this.finalAmount,
      message: message ?? this.message,
    );
  }

    static const empty = ValidatePromotionResponse(
    valid: false,
    message: '',
  );

  @override
  List<Object?> get props => [
    valid,
    code,
    description,
    discountAmount,
    finalAmount,
    message,
  ];
}