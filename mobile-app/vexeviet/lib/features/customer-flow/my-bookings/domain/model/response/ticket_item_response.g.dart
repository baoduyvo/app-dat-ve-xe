// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'ticket_item_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

TicketItemResponse _$TicketItemResponseFromJson(Map<String, dynamic> json) =>
    TicketItemResponse(
      ticketId: (json['ticketId'] as num).toInt(),
      ticketCode: json['ticketCode'] as String,
      ticketUuid: json['ticketUuid'] as String,
      seatNumber: json['seatNumber'] as String,
      qrCodeData: json['qrCodeData'] as String,
      qrCodeImageUrl: json['qrCodeImageUrl'] as String,
      isUsed: json['isUsed'] as bool,
      usedAt: json['usedAt'] as String?,
      issuedAt: json['issuedAt'] as String?,
    );

Map<String, dynamic> _$TicketItemResponseToJson(TicketItemResponse instance) =>
    <String, dynamic>{
      'ticketId': instance.ticketId,
      'ticketCode': instance.ticketCode,
      'ticketUuid': instance.ticketUuid,
      'seatNumber': instance.seatNumber,
      'qrCodeData': instance.qrCodeData,
      'qrCodeImageUrl': instance.qrCodeImageUrl,
      'isUsed': instance.isUsed,
      'usedAt': instance.usedAt,
      'issuedAt': instance.issuedAt,
    };
