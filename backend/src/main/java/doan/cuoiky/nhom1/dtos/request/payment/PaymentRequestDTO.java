package doan.cuoiky.nhom1.dtos.request.payment;

import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequestDTO {

  @NotNull(message = "Payment method is required")
  private PaymentMethod paymentMethod;

  @NotNull(message = "Amount is required")
  @Min(value = 1000, message = "Amount must be at least 1000 VND")
  private Long amount;

  @NotBlank(message = "Booking info is required")
  private String bookingInfo;

  @NotNull(message = "Booking ID is required")
  private Long bookingId;
}
