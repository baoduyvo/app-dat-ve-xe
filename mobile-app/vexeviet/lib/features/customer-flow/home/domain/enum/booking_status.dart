import 'package:json_annotation/json_annotation.dart';

enum BookingStatus {
  @JsonValue('PENDING')
  pending,
  @JsonValue('CONFIRMED')
  confirmed,
  @JsonValue('COMPLETED')
  completed,
  @JsonValue('CANCELLED')
  cancelled,
}

extension BookingStatusExt on BookingStatus {
  String value() {
    switch (this) {
      case BookingStatus.pending:
        return "PENDING";
      case BookingStatus.confirmed:
        return "CONFIRMED";
      case BookingStatus.completed:
        return "COMPLETED";
      case BookingStatus.cancelled:
        return "CANCELLED";
    }
  }

  String label() {
    switch (this) {
      case BookingStatus.pending:
        return "Pending";
      case BookingStatus.confirmed:
        return "Confirmed";
      case BookingStatus.completed:
        return "Completed";
      case BookingStatus.cancelled:
        return "Cancelled";
    }
  }
}
