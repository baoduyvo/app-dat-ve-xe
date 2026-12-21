package doan.cuoiky.nhom1.dtos.request.trip;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Date;
import lombok.*;

@Data
public class TripCreateRequestDTO {
  @Schema(description = "Trip code", example = "TRIP001", defaultValue = "TRIP-DEFAULT")
  @NotBlank(message = "Trip code must not be empty")
  private String tripCode;

  @Schema(
      description = "Departure time",
      example = "2025-01-15T08:00:00Z",
      defaultValue = "2025-01-01T00:00:00Z")
  @NotNull(message = "Departure time must not be empty")
  private Date departureTime;

  @Schema(
      description = "Arrival time",
      example = "2025-01-15T12:30:00Z",
      defaultValue = "2025-01-01T01:00:00Z")
  @NotNull(message = "Arrival time must not be empty")
  private Date arrivalTime;

  @Schema(description = "Base ticket price", example = "250000.00", defaultValue = "100000.00")
  @NotNull(message = "Base price must not be empty")
  @DecimalMin(value = "0.0", inclusive = false, message = "Base price must be greater than 0")
  private BigDecimal basePrice;

  @Schema(description = "Total number of seats", example = "45", defaultValue = "40")
  @NotNull(message = "Total seats must not be empty")
  @Min(value = 1, message = "Total seats must be greater than 0")
  private Integer totalSeats;

  @Schema(description = "Available seats", example = "40", defaultValue = "40")
  @NotNull(message = "Available seats must not be empty")
  @Min(value = 0, message = "Available seats must be >= 0")
  private Integer availableSeats;

  @Schema(description = "Trip status", example = "SCHEDULED", defaultValue = "SCHEDULED")
  @NotBlank(message = "Status must not be empty")
  private String status;

  @Schema(description = "Whether the trip is published", example = "true", defaultValue = "true")
  @NotNull(message = "Published field must not be empty")
  private Boolean published;

  @NotNull(message = "Id Vehicle cannot be null")
  @Schema(example = "1", defaultValue = "1", description = "Id Vehicle")
  private Long vehicleId;

  @NotNull(message = "Id Route cannot be null")
  @Schema(example = "1", defaultValue = "1", description = "Id Route")
  private Integer routeId;
}
