package doan.cuoiky.nhom1.dtos.reponse.my_booking;

import java.math.BigDecimal;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CancellationFeeResponseDTO {

  private BigDecimal totalAmount;
  private BigDecimal cancellationFee;
  private BigDecimal refundAmount;
}
