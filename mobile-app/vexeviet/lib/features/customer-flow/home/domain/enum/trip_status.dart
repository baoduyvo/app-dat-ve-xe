import 'package:flutter/material.dart';
import 'package:json_annotation/json_annotation.dart';

enum TripStatus {
  @JsonValue('SCHEDULED')
  scheduled,
  @JsonValue('IN_PROGRESS')
  inProgress,
  @JsonValue('COMPLETED')
  completed,
  @JsonValue('CANCELLED')
  cancelled,
}

extension TripStatusExt on TripStatus {
  String label() {
    switch (this) {
      case TripStatus.scheduled:
        return "Đã lên lịch";
      case TripStatus.inProgress:
        return "Đang chạy";
      case TripStatus.completed:
        return "Hoàn thành";
      case TripStatus.cancelled:
        return "Đã hủy";
    }
  }

  Color color(ColorScheme colorScheme) {
    switch (this) {
      case TripStatus.scheduled:
        return Colors.blue;
      case TripStatus.inProgress:
        return Colors.green;
      case TripStatus.completed:
        return Colors.grey;
      case TripStatus.cancelled:
        return Colors.red;
    }
  }
}
