package doan.cuoiky.nhom1.dtos.reponse.operator_booking;

import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OperatorBookingStatisticsDTO {

  private Long totalBookings;
  private Long confirmedBookings;
  private Long pendingBookings;
  private Long cancelledBookings;
  private BigDecimal totalRevenue;

  // Additional calculated fields
  public Double getConfirmationRate() {
    if (totalBookings == 0) return 0.0;
    return (confirmedBookings * 100.0) / totalBookings;
  }

  public Double getCancellationRate() {
    if (totalBookings == 0) return 0.0;
    return (cancelledBookings * 100.0) / totalBookings;
  }
}
