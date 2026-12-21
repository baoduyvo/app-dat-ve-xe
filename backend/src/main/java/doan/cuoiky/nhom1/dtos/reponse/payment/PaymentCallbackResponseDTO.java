package doan.cuoiky.nhom1.dtos.reponse.payment;

import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentCallbackResponseDTO {

  private PaymentStatus status;
  private String message;
  private String bookingId;
  private String transactionNo;
  private Long amount;
  private String bankCode;
  private String payDate;

  public boolean isValid() {
    return status != PaymentStatus.INVALID;
  }

  public boolean isSuccess() {
    return status == PaymentStatus.SUCCESS;
  }

  public static PaymentCallbackResponseDTO successAlreadyProcessed() {
    return PaymentCallbackResponseDTO.builder()
        .status(PaymentStatus.SUCCESS)
        .message("Payment already processed")
        .build();
  }

  public static PaymentCallbackResponseDTO invalidSignature() {
    return PaymentCallbackResponseDTO.builder()
        .status(PaymentStatus.INVALID)
        .message("Invalid payment signature")
        .build();
  }
}
