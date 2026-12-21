package doan.cuoiky.nhom1.dtos.reponse.route;

import com.fasterxml.jackson.annotation.JsonInclude;
import doan.cuoiky.nhom1.dtos.reponse.points.PickupPointReponseDTO;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RouteReponseDTO {
  private RouteReponse route;

  @Data
  public static class PickUpsResponse {
    private RouteReponseDTO.RouteReponse route;
    private List<PickupPointReponseDTO.PickupPointReponse> pickups;
  }

  @Data
  public static class RouteReponse {
    private UUID uuid;
    private Long id;
    private String name;
    private String fromProvince;
    private String fromCity;
    private String toProvince;
    private String toCity;
    private BigDecimal distanceKm;
    private Integer estimatedDurationMinutes;
    private Boolean isPopular;
    private Boolean isActive;
  }

  @Data
  public static class NameProvinceResponse {
    private String province;
  }
}
