package doan.cuoiky.nhom1.dtos.reponse.operator;

import com.fasterxml.jackson.annotation.JsonInclude;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.vehicle.VehicleReponseDTO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import lombok.*;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OperatorResponseDTO {

  private OperatorResponse operator;

  @Data
  public static class OperatorSettingsResponse {
    private OperatorResponseDTO.OperatorResponse operator;
    private List<OperatorSettingResponseDTO.SettingResponse> settings;
  }

  @Data
  public static class VehiclesResponse {
    private OperatorResponseDTO.OperatorResponse operator;
    private List<VehicleReponseDTO.VehicleReponse> vehicles;
  }

  @Data
  public static class TripsResponse {
    private OperatorResponseDTO.OperatorResponse operator;
    private List<TripResponseDTO.TripResponse> trips;
  }

  @Data
  public static class OperatorRevenueResponseDTO {
    private LocalDate statDate;
    private BigDecimal totalRevenue;
    private Long totalTripsToday;
    private Long totalTicketsBookedToday;
    private Long activeVehicles;
  }

  @Data
  public static class OperatorResponse {
    private UUID uuid;
    private Long id;
    private String name;
    private String slug;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String country;
    private String postalCode;
    private String logoUrl;
    private String description;
    private Boolean isActive;
  }
}
