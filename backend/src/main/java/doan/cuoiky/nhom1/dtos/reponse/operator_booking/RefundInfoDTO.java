package doan.cuoiky.nhom1.dtos.reponse.operator_booking;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundInfoDTO {

  private Long id;
  private Long requestedAmount;
  private Long approvedAmount;
  private Long cancellationFee;
  private String status;
  private String reason;
  private String requestedAt;
  private String completedAt;
}
