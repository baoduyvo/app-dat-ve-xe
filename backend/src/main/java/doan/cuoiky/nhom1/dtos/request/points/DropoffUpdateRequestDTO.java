package doan.cuoiky.nhom1.dtos.request.points;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class DropoffUpdateRequestDTO {
  @NotBlank(message = "Location name cannot be blank")
  @Size(max = 255, message = "Location name must not exceed 255 characters")
  @Schema(
      example = "Ben Xe My Dinh",
      defaultValue = "Ben Xe My Dinh",
      description = "Location name")
  private String locationName;

  @NotBlank(message = "Address cannot be blank")
  @Size(max = 500, message = "Address must not exceed 500 characters")
  @Schema(
      example = "My Dinh, Nam Tu Liem, Ha Noi",
      defaultValue = "My Dinh, Nam Tu Liem, Ha Noi",
      description = "Full address of location")
  private String address;

  @NotNull(message = "Latitude cannot be null")
  @Schema(example = "21.028511", defaultValue = "21.028511", description = "Latitude coordinate")
  private BigDecimal latitude;

  @NotNull(message = "Longitude cannot be null")
  @Schema(example = "105.804817", defaultValue = "105.804817", description = "Longitude coordinate")
  private BigDecimal longitude;

  @NotNull(message = "Display order cannot be null")
  @Schema(example = "1", defaultValue = "1", description = "Display order of location in route")
  private Integer displayOrder;

  @NotNull(message = "Active status cannot be null")
  @Schema(example = "true", defaultValue = "true", description = "Active status")
  private Boolean isActive;

  @NotNull(message = "Route ID cannot be null")
  @Schema(example = "1", defaultValue = "1", description = "Route ID")
  private Integer routesId;
}
