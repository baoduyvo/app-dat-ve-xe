import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';
import 'package:vexeviet/features/customer-flow/home/domain/enum/seat_instances_status.dart';

part 'seat_response.g.dart';

@JsonSerializable()
class SeatResponse extends Equatable {
  final int seatInstanceId;
  final String seatNumber;
  final String seatType;
  final int rowNumber;
  final int columnNumber;
  final int price;
  final SeatInstancesStatus status;
  final String? heldUntil;
  final bool heldByMe;

  const SeatResponse({
    required this.seatInstanceId,
    required this.seatNumber,
    required this.seatType,
    required this.rowNumber,
    required this.columnNumber,
    required this.price,
    required this.status,
    this.heldUntil,
    required this.heldByMe,
  });

  factory SeatResponse.fromJson(Map<String, dynamic> json) =>
      _$SeatResponseFromJson(json);

  Map<String, dynamic> toJson() => _$SeatResponseToJson(this);

  SeatResponse copyWith({
    int? seatInstanceId,
    String? seatNumber,
    String? seatType,
    int? rowNumber,
    int? columnNumber,
    int? price,
    SeatInstancesStatus? status,
    String? heldUntil,
    bool? heldByMe,
  }) {
    return SeatResponse(
      seatInstanceId: seatInstanceId ?? this.seatInstanceId,
      seatNumber: seatNumber ?? this.seatNumber,
      seatType: seatType ?? this.seatType,
      rowNumber: rowNumber ?? this.rowNumber,
      columnNumber: columnNumber ?? this.columnNumber,
      price: price ?? this.price,
      status: status ?? this.status,
      heldUntil: heldUntil ?? this.heldUntil,
      heldByMe: heldByMe ?? this.heldByMe,
    );
  }

  static const empty = SeatResponse(
    seatInstanceId: -1,
    seatNumber: '',
    seatType: '',
    rowNumber: 0,
    columnNumber: 0,
    price: 0,
    status: SeatInstancesStatus.available,
    heldUntil: null,
    heldByMe: false,
  );

  @override
  List<Object?> get props => [
    seatInstanceId,
    seatNumber,
    seatType,
    rowNumber,
    columnNumber,
    price,
    status,
    heldUntil,
    heldByMe,
  ];
}
