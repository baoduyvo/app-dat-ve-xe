package doan.cuoiky.nhom1.dtos.request.vehicle;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;
import lombok.Data;

@Data
public class VehicleUpdateRequestDTO {

  @NotBlank(message = "Plate number cannot be blank")
  @Size(max = 20, message = "Plate number must not exceed 20 characters")
  @Schema(example = "30A-12345", defaultValue = "30A-12345", description = "Vehicle plate number")
  private String plateNumber;

  @NotBlank(message = "Vehicle type cannot be blank")
  @Size(max = 50, message = "Vehicle type must not exceed 50 characters")
  @Schema(example = "Bus", defaultValue = "Bus", description = "Type of vehicle")
  private String vehicleType;

  @Size(max = 100, message = "Brand must not exceed 100 characters")
  @Schema(example = "Toyota", defaultValue = "Toyota", description = "Vehicle brand")
  private String brand;

  @Size(max = 100, message = "Model must not exceed 100 characters")
  @Schema(example = "Hiace", defaultValue = "Hiace", description = "Vehicle model")
  private String model;

  @Schema(example = "2020", defaultValue = "2020", description = "Manufacture year of the vehicle")
  private Integer manufactureYear;

  @NotNull(message = "Total seats cannot be null")
  @Schema(example = "45", defaultValue = "45", description = "Total number of seats")
  private Integer totalSeats;

  @Schema(example = "2", defaultValue = "2", description = "Number of floors")
  private Integer floorCount;

  @Schema(
      example = "{\"wifi\": true, \"ac\": true}",
      defaultValue = "{}",
      description = "Amenities available on the vehicle")
  private Map<String, Object> amenities;

  @Schema(
      example = "{\"1A\": \"available\", \"1B\": \"booked\"}",
      defaultValue = "{}",
      description = "Seat map configuration")
  private Map<String, Object> seatMapConfig;

  @Schema(example = "true", defaultValue = "true", description = "Whether the vehicle is active")
  private Boolean active;
}
