// GENERATED CODE - DO NOT MODIFY BY HAND

part of 'my_booking_response.dart';

// **************************************************************************
// JsonSerializableGenerator
// **************************************************************************

MyBookingResponse _$MyBookingResponseFromJson(Map<String, dynamic> json) =>
    MyBookingResponse(
      bookingId: (json['bookingId'] as num).toInt(),
      bookingCode: json['bookingCode'] as String,
      bookingStatus: json['bookingStatus'] as String,
      paymentStatus: json['paymentStatus'] as String,
      operatorName: json['operatorName'] as String,
      operatorLogoUrl: json['operatorLogoUrl'] as String?,
      fromProvince: json['fromProvince'] as String,
      toProvince: json['toProvince'] as String,
      departureTime: json['departureTime'] as String,
      departureDate: json['departureDate'] as String,
      departureDateTime: json['departureDateTime'] as String,
      pickup: LocationInfoResponse.fromJson(
        json['pickup'] as Map<String, dynamic>,
      ),
      dropoff: LocationInfoResponse.fromJson(
        json['dropoff'] as Map<String, dynamic>,
      ),
      seats: json['seats'] as String,
      totalSeats: (json['totalSeats'] as num?)?.toInt(),
      totalPrice: (json['totalPrice'] as num).toDouble(),
      subtotal: (json['subtotal'] as num).toDouble(),
      discountAmount: (json['discountAmount'] as num).toDouble(),
      tickets: (json['tickets'] as List<dynamic>)
          .map((e) => TicketItemResponse.fromJson(e as Map<String, dynamic>))
          .toList(),
      passenger: PassengerInfoResponse.fromJson(
        json['passenger'] as Map<String, dynamic>,
      ),
      timestamps: BookingTimestampsResponse.fromJson(
        json['timestamps'] as Map<String, dynamic>,
      ),
      notes: json['notes'] as String?,
    );

Map<String, dynamic> _$MyBookingResponseToJson(MyBookingResponse instance) =>
    <String, dynamic>{
      'bookingId': instance.bookingId,
      'bookingCode': instance.bookingCode,
      'bookingStatus': instance.bookingStatus,
      'paymentStatus': instance.paymentStatus,
      'operatorName': instance.operatorName,
      'operatorLogoUrl': instance.operatorLogoUrl,
      'fromProvince': instance.fromProvince,
      'toProvince': instance.toProvince,
      'departureTime': instance.departureTime,
      'departureDate': instance.departureDate,
      'departureDateTime': instance.departureDateTime,
      'pickup': instance.pickup,
      'dropoff': instance.dropoff,
      'seats': instance.seats,
      'totalSeats': instance.totalSeats,
      'totalPrice': instance.totalPrice,
      'subtotal': instance.subtotal,
      'discountAmount': instance.discountAmount,
      'tickets': instance.tickets,
      'passenger': instance.passenger,
      'timestamps': instance.timestamps,
      'notes': instance.notes,
    };
