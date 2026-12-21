package doan.cuoiky.nhom1.dtos.mapper.booking;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingListResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.PaymentInfoDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.RefundInfoDTO;
import java.util.stream.Collectors;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OperatorBookingMapper {

  @Mapping(target = "tripId", source = "booking.trip.id")
  @Mapping(target = "routeName", source = "booking.trip.route.name")
  @Mapping(
      target = "departureTime",
      expression =
          "java(booking.getTrip().getDepartureTime() != null ? booking.getTrip().getDepartureTime().toString() : null)")
  @Mapping(
      target = "arrivalTime",
      expression =
          "java(booking.getTrip().getArrivalTime() != null ? booking.getTrip().getArrivalTime().toString() : null)")
  @Mapping(
      target = "totalPrice",
      expression =
          "java(booking.getTotalPrice() != null ? booking.getTotalPrice().longValue() : null)")
  @Mapping(target = "status", expression = "java(booking.getStatus().name())")
  @Mapping(target = "paymentStatus", expression = "java(booking.getPaymentStatus().name())")
  @Mapping(
      target = "pickupPointName",
      expression =
          "java(booking.getPickupPoint() != null ? booking.getPickupPoint().getLocationName() : null)")
  @Mapping(
      target = "dropoffPointName",
      expression =
          "java(booking.getDropoffPoint() != null ? booking.getDropoffPoint().getLocationName() : null)")
  @Mapping(
      target = "reservedAt",
      expression =
          "java(booking.getReservedAt() != null ? booking.getReservedAt().toString() : null)")
  @Mapping(
      target = "confirmedAt",
      expression =
          "java(booking.getConfirmedAt() != null ? booking.getConfirmedAt().toString() : null)")
  @Mapping(target = "seatNumbers", ignore = true)
  // Tắt builder để MapStruct gọi được @AfterMapping
  @BeanMapping(builder = @Builder(disableBuilder = true))
  OperatorBookingListResponseDTO toListResponseDTO(Booking booking);

  @AfterMapping
  default void setSeatNumbers(
      @MappingTarget OperatorBookingListResponseDTO response, Booking booking) {
    if (booking.getSeatNumbersJson() != null && !booking.getSeatNumbersJson().isEmpty()) {
      response.setSeatNumbers(String.join(", ", booking.getSeatNumbersJson()));
    }
  }

  @Mapping(target = "tripId", source = "booking.trip.id")
  @Mapping(target = "routeName", source = "booking.trip.route.name")
  @Mapping(target = "departureLocation", source = "booking.trip.route.fromProvince")
  @Mapping(target = "arrivalLocation", source = "booking.trip.route.toProvince")
  @Mapping(
      target = "departureTime",
      expression =
          "java(booking.getTrip().getDepartureTime() != null ? booking.getTrip().getDepartureTime().toString() : null)")
  @Mapping(
      target = "arrivalTime",
      expression =
          "java(booking.getTrip().getArrivalTime() != null ? booking.getTrip().getArrivalTime().toString() : null)")
  @Mapping(
      target = "vehicleType",
      expression =
          "java(booking.getTrip().getVehicle() != null ? booking.getTrip().getVehicle().getVehicleType() : null)")
  @Mapping(
      target = "licensePlate",
      expression =
          "java(booking.getTrip().getVehicle() != null ? booking.getTrip().getVehicle().getPlateNumber() : null)")
  @Mapping(target = "seatNumbers", source = "booking.seatNumbersJson")
  @Mapping(
      target = "subtotal",
      expression = "java(booking.getSubtotal() != null ? booking.getSubtotal().longValue() : null)")
  @Mapping(
      target = "discountAmount",
      expression =
          "java(booking.getDiscountAmount() != null ? booking.getDiscountAmount().longValue() : null)")
  @Mapping(
      target = "totalPrice",
      expression =
          "java(booking.getTotalPrice() != null ? booking.getTotalPrice().longValue() : null)")
  @Mapping(target = "status", expression = "java(booking.getStatus().name())")
  @Mapping(target = "paymentStatus", expression = "java(booking.getPaymentStatus().name())")
  @Mapping(
      target = "pickupPointName",
      expression =
          "java(booking.getPickupPoint() != null ? booking.getPickupPoint().getLocationName() : null)")
  @Mapping(
      target = "pickupPointAddress",
      expression =
          "java(booking.getPickupPoint() != null ? booking.getPickupPoint().getAddress() : null)")
  @Mapping(
      target = "dropoffPointName",
      expression =
          "java(booking.getDropoffPoint() != null ? booking.getDropoffPoint().getLocationName() : null)")
  @Mapping(
      target = "dropoffPointAddress",
      expression =
          "java(booking.getDropoffPoint() != null ? booking.getDropoffPoint().getAddress() : null)")
  @Mapping(
      target = "reservedAt",
      expression =
          "java(booking.getReservedAt() != null ? booking.getReservedAt().toString() : null)")
  @Mapping(
      target = "confirmedAt",
      expression =
          "java(booking.getConfirmedAt() != null ? booking.getConfirmedAt().toString() : null)")
  @Mapping(
      target = "cancelledAt",
      expression =
          "java(booking.getCancelledAt() != null ? booking.getCancelledAt().toString() : null)")
  @Mapping(
      target = "expiresAt",
      expression =
          "java(booking.getExpiresAt() != null ? booking.getExpiresAt().toString() : null)")
  @Mapping(target = "payments", ignore = true)
  @Mapping(target = "refund", ignore = true)
  // Tắt builder để MapStruct gọi được @AfterMapping
  @BeanMapping(builder = @Builder(disableBuilder = true))
  OperatorBookingDetailResponseDTO toDetailResponseDTO(Booking booking);

  @AfterMapping
  default void setPaymentsAndRefund(
      @MappingTarget OperatorBookingDetailResponseDTO response, Booking booking) {
    // Map payments
    if (booking.getPayments() != null && !booking.getPayments().isEmpty()) {
      response.setPayments(
          booking.getPayments().stream()
              .map(
                  payment ->
                      PaymentInfoDTO.builder()
                          .id(payment.getId())
                          .transactionId(payment.getTransactionId())
                          .amount(
                              payment.getAmount() != null ? payment.getAmount().longValue() : null)
                          .status(payment.getStatus().name())
                          .paymentMethod(payment.getPaymentMethod().name())
                          .paidAt(
                              payment.getPaidAt() != null ? payment.getPaidAt().toString() : null)
                          .build())
              .collect(Collectors.toList()));
    }

    // Map latest refund
    if (booking.getRefunds() != null && !booking.getRefunds().isEmpty()) {
      var latestRefund =
          booking.getRefunds().stream()
              .max((r1, r2) -> r1.getCreatedAt().compareTo(r2.getCreatedAt()))
              .orElse(null);

      if (latestRefund != null) {
        response.setRefund(
            RefundInfoDTO.builder()
                .id(latestRefund.getId())
                .requestedAmount(
                    latestRefund.getRequestedAmount() != null
                        ? latestRefund.getRequestedAmount().longValue()
                        : null)
                .approvedAmount(
                    latestRefund.getApprovedAmount() != null
                        ? latestRefund.getApprovedAmount().longValue()
                        : null)
                .cancellationFee(
                    latestRefund.getCancellationFee() != null
                        ? latestRefund.getCancellationFee().longValue()
                        : null)
                .status(latestRefund.getStatus().name())
                .reason(latestRefund.getReason())
                .requestedAt(
                    latestRefund.getRequestedAt() != null
                        ? latestRefund.getRequestedAt().toString()
                        : null)
                .completedAt(
                    latestRefund.getCompletedAt() != null
                        ? latestRefund.getCompletedAt().toString()
                        : null)
                .build());
      }
    }
  }
}
