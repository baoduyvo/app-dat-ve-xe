package doan.cuoiky.nhom1.dtos.request.my_booking;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.specifications.MyBookingSpecification;
import doan.cuoiky.nhom1.dtos.request.FilterRequest;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MyBookingFilterRequestDTO extends FilterRequest<Booking> {

  @Schema(description = "Booking status", example = "CONFIRMED")
  private BookingStatus status;

  @Schema(description = "Payment status", example = "PAID")
  private TransactionStatus paymentStatus;

  @Schema(description = "Departure date from", example = "2025-02-01")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate fromDate;

  @Schema(description = "Departure date to", example = "2025-02-28")
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate toDate;

  @Schema(description = "From province", example = "Ha Noi")
  private String fromProvince;

  @Schema(description = "To province", example = "Ho Chi Minh")
  private String toProvince;

  @Schema(description = "Operator ID", example = "1")
  private Long operatorId;

  @Schema(
      description = "Search keyword (booking code, passenger name/phone, location...)",
      example = "BOOK123")
  private String keyword;

  @Schema(description = "Minimum price", example = "100000")
  private Double minPrice;

  @Schema(description = "Maximum price", example = "500000")
  private Double maxPrice;

  @Override
  public Specification<Booking> specification() {
    return MyBookingSpecification.builder()
        .withStatus(status)
        .withPaymentStatus(paymentStatus)
        .withDepartureDateRange(fromDate, toDate)
        .withFromProvince(fromProvince)
        .withToProvince(toProvince)
        .withOperatorId(operatorId)
        .withKeyword(keyword)
        .withPriceRange(minPrice, maxPrice)
        .withFetchJoins()
        .build();
  }
}
