package doan.cuoiky.nhom1.dtos.reponse.vehicle;

import com.fasterxml.jackson.annotation.JsonInclude;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import java.util.Map;
import java.util.UUID;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class VehicleReponseDTO {
  private VehicleReponse vehicle;
  private OperatorResponseDTO.OperatorResponse operator;

  @Data
  public static class VehicleReponse {
    private UUID uuid;
    private Long id;
    private String plateNumber;
    private String vehicleType;
    private String brand;
    private String model;
    private Integer manufactureYear;
    private Integer totalSeats;
    private Integer floorCount;
    private Map<String, Object> amenities;
    private Map<String, Object> seatMapConfig;
    private Boolean active;
  }
}
