package doan.cuoiky.nhom1.dtos.reponse.route;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PopularTripResponseDTO {

  private Long routeId;
  private String fromProvince;
  private String toProvince;
  private String routeName;
  private BigDecimal minPrice;
  private BigDecimal maxPrice;
  private Integer totalTrips;
  private Integer totalBookings;
  private String operatorLogoUrl;
  private String operatorName;
}
