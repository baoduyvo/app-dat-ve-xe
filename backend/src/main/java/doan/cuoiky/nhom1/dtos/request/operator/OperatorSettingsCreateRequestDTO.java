package doan.cuoiky.nhom1.dtos.request.operator;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperatorSettingsCreateRequestDTO {

  @Min(value = 0, message = "Cancellation hours before must be at least 0")
  @Schema(example = "24", defaultValue = "24")
  private Integer cancellationHoursBefore;

  @DecimalMin(value = "0.0", message = "Refund percentage must be at least 0.0")
  @DecimalMax(value = "100.0", message = "Refund percentage must not exceed 100.0")
  @Schema(example = "50.0", defaultValue = "50.0")
  private BigDecimal refundPercentage;

  @Min(value = 0, message = "Booking buffer minutes must be at least 0")
  @Schema(example = "15", defaultValue = "15")
  private Integer bookingBufferMinutes;

  @DecimalMin(value = "0.0", message = "Commission percentage must be at least 0.0")
  @DecimalMax(value = "100.0", message = "Commission percentage must not exceed 100.0")
  @Schema(example = "10.0", defaultValue = "10.0")
  private BigDecimal commissionPercentage;

  @Schema(example = "true", defaultValue = "true")
  private Boolean isAutoConfirmBooking;

  @Schema(example = "true", defaultValue = "true")
  private Boolean isAllowSeatSelection;

  @NotNull(message = "Operator ID must not be null")
  @Schema(example = "1", defaultValue = "1")
  private Integer operatorsId;
}
