import 'package:json_annotation/json_annotation.dart';

enum PaymentStatus {
  @JsonValue('PENDING')
  pending,
  @JsonValue('SUCCESS')
  success,
  @JsonValue('REFUNDED')
  refunded,
  @JsonValue('FAILED')
  failed,
  @JsonValue('INVALID')
  invalid,
}

extension PaymentStatusExt on PaymentStatus {
  String get label {
    switch (this) {
      case PaymentStatus.pending:
        return 'Đang chờ thanh toán';
      case PaymentStatus.success:
        return 'Thanh toán thành công';
      case PaymentStatus.refunded:
        return 'Đã hoàn tiền';
      case PaymentStatus.failed:
        return 'Thanh toán thất bại';
      case PaymentStatus.invalid:
        return 'Thanh toán không hợp lệ';
    }
  }
}
    