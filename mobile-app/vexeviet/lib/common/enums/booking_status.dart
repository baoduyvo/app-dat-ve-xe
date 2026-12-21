import 'package:json_annotation/json_annotation.dart';

enum BookingStatus {
  @JsonValue('PENDING')
  pending,
  @JsonValue('CONFIRMED')
  confirmed,
  @JsonValue('CANCELLED')
  cancelled,
}

extension BookingStatusExt on BookingStatus {
  String label() {
    switch (this) {
      case BookingStatus.pending:
        return "Pending";
      case BookingStatus.confirmed:
        return "Confirmed";
      case BookingStatus.cancelled:
        return "Cancelled";
    }
  }
}
