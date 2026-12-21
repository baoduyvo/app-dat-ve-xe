import 'package:flutter/material.dart';
import 'package:json_annotation/json_annotation.dart';

enum SeatInstancesStatus {
  @JsonValue('AVAILABLE')
  available,
  @JsonValue('HELD')
  held,
  @JsonValue('BOOKED')
  booked,
  @JsonValue('DISABLED')
  disabled,
}

extension SeatInstancesStatusExt on SeatInstancesStatus {
  String label() {
    switch (this) {
      case SeatInstancesStatus.available:
        return "Có sẵn";
      case SeatInstancesStatus.held:
        return "Đang giữ";
      case SeatInstancesStatus.booked:
        return "Đã đặt";
      case SeatInstancesStatus.disabled:
        return "Không khả dụng";
    }
  }

  Color color(ColorScheme colorScheme) {
    switch (this) {
      case SeatInstancesStatus.available:
        return colorScheme.primary;
      case SeatInstancesStatus.held:
        return Colors.orange;
      case SeatInstancesStatus.booked:
        return Colors.grey;
      case SeatInstancesStatus.disabled:
        return Colors.red;
    }
  }
}
