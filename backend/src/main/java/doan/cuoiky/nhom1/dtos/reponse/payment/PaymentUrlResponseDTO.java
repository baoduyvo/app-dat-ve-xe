package doan.cuoiky.nhom1.dtos.reponse.payment;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentUrlResponseDTO {

  private Long amount;
  private String bookingId;
  private String bookingInfo;
  private String url;
}
