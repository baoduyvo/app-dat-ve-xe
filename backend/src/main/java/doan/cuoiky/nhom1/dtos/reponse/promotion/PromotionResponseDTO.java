package doan.cuoiky.nhom1.dtos.reponse.promotion;

import doan.cuoiky.nhom1.shared.enums.payment.DiscountType;
import java.math.BigDecimal;
import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromotionResponseDTO {

  private Long id;
  private String code;
  private String description;
  private DiscountType discountType;
  private BigDecimal discountValue;
  private BigDecimal minOrderAmount;
  private BigDecimal maxDiscountAmount;
  private Integer usageLimit;
  private Integer usedCount;
  private Instant validFrom;
  private Instant validTo;
}
