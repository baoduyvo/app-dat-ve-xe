package doan.cuoiky.nhom1.dtos.reponse.operator_booking;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInfoDTO {

  private Long id;
  private String transactionId;
  private Long amount;
  private String status;
  private String paymentMethod;
  private String paidAt;
}
