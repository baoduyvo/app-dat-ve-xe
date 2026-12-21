package doan.cuoiky.nhom1.dtos.request.trip;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.Data;

@Data
public class TripBulkCreateRequestDTO {

  @NotEmpty(message = "Trips list must not be empty")
  @Schema(description = "List of trips to create")
  private List<@Valid TripCreateRequestDTO> trips;
}
