package doan.cuoiky.nhom1.dtos.request.route;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class RouteUpdateRequestDTO {

  @NotBlank(message = "Route name cannot be blank")
  @Size(max = 255, message = "Route name must not exceed 255 characters")
  @Schema(
      example = "Ha Noi - Ho Chi Minh",
      defaultValue = "Ha Noi - Ho Chi Minh",
      description = "Route name (default value for Swagger UI)")
  private String name;

  @NotBlank(message = "From province cannot be blank")
  @Size(max = 100, message = "From province must not exceed 100 characters")
  @Schema(
      example = "Ha Noi",
      defaultValue = "Ha Noi",
      description = "Starting province (default value for Swagger UI)")
  private String fromProvince;

  @NotBlank(message = "From city cannot be blank")
  @Size(max = 100, message = "From city must not exceed 100 characters")
  @Schema(
      example = "Ba Dinh",
      defaultValue = "Ba Dinh",
      description = "Starting city (default value for Swagger UI)")
  private String fromCity;

  @NotBlank(message = "To province cannot be blank")
  @Size(max = 100, message = "To province must not exceed 100 characters")
  @Schema(
      example = "Ho Chi Minh",
      defaultValue = "Ho Chi Minh",
      description = "Destination province (default value for Swagger UI)")
  private String toProvince;

  @NotBlank(message = "To city cannot be blank")
  @Size(max = 100, message = "To city must not exceed 100 characters")
  @Schema(
      example = "District 1",
      defaultValue = "District 1",
      description = "Destination city (default value for Swagger UI)")
  private String toCity;

  @NotNull(message = "Distance cannot be null")
  @Digits(integer = 6, fraction = 2, message = "Distance must be a valid decimal number")
  @Positive(message = "Distance must be greater than 0")
  @Schema(example = "9999.50", defaultValue = "9999.50", description = "Distance in kilometers")
  private BigDecimal distanceKm;

  @NotNull(message = "Estimated duration cannot be null")
  @Positive(message = "Estimated duration must be greater than 0")
  @Schema(example = "9999", defaultValue = "9999", description = "Estimated duration in minutes")
  private Integer estimatedDurationMinutes;

  @Schema(example = "true", defaultValue = "true", description = "Popular route or not")
  private Boolean isPopular = false;

  @Schema(example = "true", defaultValue = "true", description = "Route active status")
  private Boolean isActive = true;
}
