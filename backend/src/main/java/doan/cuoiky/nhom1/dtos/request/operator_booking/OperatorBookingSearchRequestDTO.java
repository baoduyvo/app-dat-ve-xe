package doan.cuoiky.nhom1.dtos.request.operator_booking;

import com.google.auto.value.AutoValue.Builder;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.specifications.OperatorBookingSpecification;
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

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class OperatorBookingSearchRequestDTO extends FilterRequest<Booking> {

  private BookingStatus status;

  private TransactionStatus paymentStatus;

  @Schema(example = "2026-01-01")
  private LocalDate fromDate;

  @Schema(example = "2026-01-31")
  private LocalDate toDate;

  private String keyword;

  @Override
  public Specification<Booking> specification() {
    return OperatorBookingSpecification.builder()
        .withStatus(status)
        .withPaymentStatus(paymentStatus)
        .withDepartureTime(fromDate, toDate)
        .withKeyword(keyword)
        .build();
  }
}
