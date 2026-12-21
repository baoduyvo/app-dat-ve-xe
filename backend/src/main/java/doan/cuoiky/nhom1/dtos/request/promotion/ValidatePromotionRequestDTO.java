package doan.cuoiky.nhom1.dtos.request.promotion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidatePromotionRequestDTO {

  @NotBlank(message = "Promotion code is required")
  private String code;

  @NotNull(message = "Trip ID is required")
  private Long tripId;

  @NotNull(message = "Subtotal is required")
  private Double subtotal;
}
