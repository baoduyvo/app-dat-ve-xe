package doan.cuoiky.nhom1.dtos.reponse.refund;

import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundDetailResponseDTO {

  private Long id;
  private Long bookingId;
  private String bookingCode;
  private Long paymentId;

  private BigDecimal requestedAmount;
  private BigDecimal approvedAmount;
  private BigDecimal cancellationFee;

  private RefundStatus status;
  private String reason;
  private String description;

  private Instant requestedAt;
  private Instant processedAt;
  private Instant completedAt;

  private String requestedByName;
  private String requestedByEmail;

  private String processedByName;
  private String processedByEmail;

  // Trip info for context
  private String tripRoute;
  private Instant tripDepartureTime;

  // Calculation details
  private Long hoursUntilDeparture;
  private String feePolicy;
}
