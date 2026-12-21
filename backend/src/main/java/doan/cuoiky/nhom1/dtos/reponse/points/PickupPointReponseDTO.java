package doan.cuoiky.nhom1.dtos.reponse.points;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PickupPointReponseDTO {
  private PickupPointReponse pickup;

  @Data
  public static class PickupPointReponse {
    private UUID uuid;
    private Long id;
    private String locationName;
    private String address;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Integer displayOrder;
    private Boolean isActive;
  }
}
