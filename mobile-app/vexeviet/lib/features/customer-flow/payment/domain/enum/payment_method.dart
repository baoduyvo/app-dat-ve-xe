import 'package:json_annotation/json_annotation.dart';

enum PaymentMethod {
  @JsonValue('VN_PAY')
  vnPay,
  @JsonValue('PAYPAL')
  paypal,
}

extension PaymentMethodExt on PaymentMethod {
  String get label {
    switch (this) {
      case PaymentMethod.vnPay:
        return 'VNPay';
      case PaymentMethod.paypal:
        return 'PayPal';
    }
  }
}
