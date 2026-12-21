package doan.cuoiky.nhom1.dtos.request.refund;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundProcessDTO {

  @NotNull(message = "Approved status is required")
  private boolean approved;

  // Required if rejected
  private String reason;
}
