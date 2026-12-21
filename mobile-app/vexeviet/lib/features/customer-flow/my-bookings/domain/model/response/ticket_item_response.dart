import 'package:equatable/equatable.dart';
import 'package:json_annotation/json_annotation.dart';

part 'ticket_item_response.g.dart';

@JsonSerializable()
class TicketItemResponse extends Equatable {
  final int ticketId;
  final String ticketCode;
  final String ticketUuid;
  final String seatNumber;
  final String qrCodeData;
  final String qrCodeImageUrl;
  final bool isUsed;
  final String? usedAt;
  final String? issuedAt;

  const TicketItemResponse({
    required this.ticketId,
    required this.ticketCode,
    required this.ticketUuid,
    required this.seatNumber,
    required this.qrCodeData,
    required this.qrCodeImageUrl,
    required this.isUsed,
    this.usedAt,
    required this.issuedAt,
  });

  factory TicketItemResponse.fromJson(Map<String, dynamic> json) =>
      _$TicketItemResponseFromJson(json);

  Map<String, dynamic> toJson() => _$TicketItemResponseToJson(this);

  static const empty = TicketItemResponse(
    ticketId: -1,
    ticketCode: '',
    ticketUuid: '',
    seatNumber: '',
    qrCodeData: '',
    qrCodeImageUrl: '',
    isUsed: false,
    usedAt: null,
    issuedAt: null,
  );

  @override
  List<Object?> get props => [
        ticketId,
        ticketCode,
        ticketUuid,
        seatNumber,
        qrCodeData,
        qrCodeImageUrl,
        isUsed,
        usedAt,
        issuedAt,
      ];
}