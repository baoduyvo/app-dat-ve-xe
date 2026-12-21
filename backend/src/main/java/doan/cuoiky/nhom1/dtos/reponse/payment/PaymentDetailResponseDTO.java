package doan.cuoiky.nhom1.dtos.reponse.payment;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentDetailResponseDTO {

  private Long bookingId;
  private String bookingCode;
  private Long amount;
  private String status;
  private String paymentMethod;
  private String transactionId;
  private String providerTransactionId;
  private String paidAt;
  private String refundedAt;
}
