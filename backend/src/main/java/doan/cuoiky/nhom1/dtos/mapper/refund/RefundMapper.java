package doan.cuoiky.nhom1.dtos.mapper.refund;

import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dtos.reponse.refund.RefundDetailResponseDTO;
import java.time.Duration;
import java.time.Instant;
import org.mapstruct.AfterMapping;
import org.mapstruct.BeanMapping;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RefundMapper {

  @Mapping(target = "bookingId", source = "refund.booking.id")
  @Mapping(target = "bookingCode", source = "refund.booking.bookingCode")
  @Mapping(target = "paymentId", source = "refund.payment.id")
  @Mapping(
      target = "requestedAmount",
      expression = "java(refund.getRequestedAmount() != null ? refund.getRequestedAmount() : null)")
  @Mapping(
      target = "approvedAmount",
      expression = "java(refund.getApprovedAmount() != null ? refund.getApprovedAmount() : null)")
  @Mapping(
      target = "cancellationFee",
      expression = "java(refund.getCancellationFee() != null ? refund.getCancellationFee() : null)")
  @Mapping(target = "status", source = "refund.status")
  @Mapping(target = "reason", source = "refund.reason")
  @Mapping(target = "description", source = "refund.description")
  @Mapping(target = "requestedAt", source = "refund.requestedAt")
  @Mapping(target = "processedAt", source = "refund.processedAt")
  @Mapping(target = "completedAt", source = "refund.completedAt")
  @Mapping(target = "requestedByName", source = "refund.requestedByUser.fullName")
  @Mapping(target = "requestedByEmail", source = "refund.requestedByUser.email")
  @Mapping(
      target = "processedByName",
      expression =
          "java(refund.getProcessedByUser() != null ? refund.getProcessedByUser().getFullName() : null)")
  @Mapping(
      target = "processedByEmail",
      expression =
          "java(refund.getProcessedByUser() != null ? refund.getProcessedByUser().getEmail() : null)")
  @Mapping(target = "tripRoute", source = "refund.booking.trip.route.name")
  @Mapping(
      target = "tripDepartureTime",
      expression =
          "java(refund.getBooking().getTrip().getDepartureTime() != null ? refund.getBooking().getTrip().getDepartureTime() : null)")
  @Mapping(target = "hoursUntilDeparture", ignore = true)
  @Mapping(target = "feePolicy", ignore = true)
  // Tắt builder để MapStruct gọi được @AfterMapping
  @BeanMapping(builder = @Builder(disableBuilder = true))
  RefundDetailResponseDTO toRefundDetailResponseDTO(Refund refund);

  @AfterMapping
  default void calculateAdditionalFields(
      @MappingTarget RefundDetailResponseDTO response, Refund refund) {
    if (refund.getBooking() != null && refund.getBooking().getTrip() != null) {
      Instant departureTime = refund.getBooking().getTrip().getDepartureTime();
      if (departureTime != null) {
        Instant now = Instant.now();
        Duration duration = Duration.between(now, departureTime);
        long hoursUntilDeparture = duration.toHours();

        response.setHoursUntilDeparture(hoursUntilDeparture);
        response.setFeePolicy(determineFeePolicy(hoursUntilDeparture));
      }
    }
  }

  default String determineFeePolicy(long hoursUntilDeparture) {
    if (hoursUntilDeparture >= 24) {
      return "10% cancellation fee (24+ hours before departure)";
    } else if (hoursUntilDeparture >= 6) {
      return "30% cancellation fee (6-24 hours before departure)";
    } else if (hoursUntilDeparture >= 2) {
      return "50% cancellation fee (2-6 hours before departure)";
    } else {
      return "No refund available (less than 2 hours before departure)";
    }
  }
}
