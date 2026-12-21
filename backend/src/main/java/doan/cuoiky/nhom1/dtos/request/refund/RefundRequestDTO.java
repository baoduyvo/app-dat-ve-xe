package doan.cuoiky.nhom1.dtos.request.refund;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequestDTO {

  @NotBlank(message = "Reason is required")
  @Size(max = 100, message = "Reason must not exceed 100 characters")
  private String reason;

  @Size(max = 500, message = "Description must not exceed 500 characters")
  private String description;
}
