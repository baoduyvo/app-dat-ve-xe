import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/common/extensions/format_number_money_ext.dart';

part 'promotion_response.g.dart';

@JsonSerializable()
class PromotionResponse extends Equatable{
  final int id;
  final String code;
  final String description;
  final String discountType;
  final double discountValue;
  final double? minOrderAmount;
  final double? maxDiscountAmount;
  final int? usageLimit;
  final int usedCount;
  final String validFrom;
  final String validTo;

  const PromotionResponse({
    required this.id,
    required this.code,
    required this.description,
    required this.discountType,
    required this.discountValue,
    this.minOrderAmount,
    this.maxDiscountAmount,
    this.usageLimit,
    required this.usedCount,
    required this.validFrom,
    required this.validTo,
  });

  factory PromotionResponse.fromJson(Map<String, dynamic> json) =>
      _$PromotionResponseFromJson(json);

  Map<String, dynamic> toJson() => _$PromotionResponseToJson(this);

  String get displayDiscount {
    if (discountType == 'PERCENTAGE') {
      return '${discountValue.toInt()}%';
    } else {
      return discountValue.formatVND;
    }
  }

  PromotionResponse copyWith({
    int? id,
    String? code,
    String? description,
    String? discountType,
    double? discountValue,
    double? minOrderAmount,
    double? maxDiscountAmount,
    int? usageLimit,
    int? usedCount,
    String? validFrom,
    String? validTo,
  }) {
    return PromotionResponse(
      id: id ?? this.id,
      code: code ?? this.code,
      description: description ?? this.description,
      discountType: discountType ?? this.discountType,
      discountValue: discountValue ?? this.discountValue,
      minOrderAmount: minOrderAmount ?? this.minOrderAmount,
      maxDiscountAmount: maxDiscountAmount ?? this.maxDiscountAmount,
      usageLimit: usageLimit ?? this.usageLimit,
      usedCount: usedCount ?? this.usedCount,
      validFrom: validFrom ?? this.validFrom,
      validTo: validTo ?? this.validTo,
    );
  }

  static const empty = PromotionResponse(
    id: -1,
    code: '',
    description: '',
    discountType: '',
    discountValue: 0,
    usedCount: 0,
    validFrom: '',
    validTo: '',
  );

    @override
  List<Object?> get props => [
    id,
    code,
    description,
    discountType,
    discountValue,
    minOrderAmount,
    maxDiscountAmount,
    usageLimit,
    usedCount,
    validFrom,
    validTo,
  ];
}