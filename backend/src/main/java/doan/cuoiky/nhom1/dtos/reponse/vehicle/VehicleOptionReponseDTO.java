package doan.cuoiky.nhom1.dtos.reponse.vehicle;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VehicleOptionReponseDTO {

  @Data
  public static class VehicleOptionReponse {
    private Long id;
    private String code;
    private String name;
    private Integer totalSeats;
    private Integer floorCount;
  }
}
