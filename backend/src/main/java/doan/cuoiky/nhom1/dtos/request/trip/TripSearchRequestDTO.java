package doan.cuoiky.nhom1.dtos.request.trip;

import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.specifications.TripSpecification;
import doan.cuoiky.nhom1.dtos.request.FilterRequest;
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
public class TripSearchRequestDTO extends FilterRequest<Trip> {

  @Schema(
      description = "From province",
      example = "Ha Noi",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String fromProvince;

  @Schema(
      description = "To province",
      example = "Ho Chi Minh",
      requiredMode = Schema.RequiredMode.REQUIRED)
  private String toProvince;

  @Schema(
      description = "Departure date (from)",
      example = "2025-01-10",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate fromDate;

  @Schema(
      description = "Departure date (to)",
      example = "2025-01-10",
      requiredMode = Schema.RequiredMode.REQUIRED)
  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
  private LocalDate toDate;

  @Override
  public Specification<Trip> specification() {
    TripSpecification builder =
        TripSpecification.builder()
            .withFromProvince(fromProvince)
            .withToProvince(toProvince)
            .withDepartureTimeRange(fromDate, toDate)
            .withFetchJoins();

    return builder.build();
  }
}
