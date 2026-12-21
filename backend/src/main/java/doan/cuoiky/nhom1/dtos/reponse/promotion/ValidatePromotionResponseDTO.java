package doan.cuoiky.nhom1.dtos.reponse.promotion;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidatePromotionResponseDTO {

  private boolean valid;
  private String code;
  private String description;
  private BigDecimal discountAmount;
  private BigDecimal finalAmount;
  private String message;
}
