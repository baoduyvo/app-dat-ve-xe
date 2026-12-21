package doan.cuoiky.nhom1.controllers.operator;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripResponseDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripBulkCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripUpdateRequestDTO;
import doan.cuoiky.nhom1.services.trip.TripService;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('OPERATOR')")
@RestController
@RequestMapping("/api/v1/trips")
@RequiredArgsConstructor
@Tag(name = "Operator - Trip Management", description = "Operators Trip API")
public class TripController {

  private final TripService tripService;

  @ApiOrder(value = 1)
  @Operation(summary = "Create Trips", description = "Return Trips")
  @PostMapping(value = "")
  public ResponseEntity<BaseResponse<TripResponseDTO>> trips(
      @Valid @RequestBody TripCreateRequestDTO request) {

    var response = tripService.create(request);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 2)
  @Operation(summary = "Get trips by id", description = "Return trips details")
  @GetMapping("/{id}")
  public ResponseEntity<BaseResponse<TripResponseDTO>> getById(
      @Parameter(example = "1", description = "Trips ID", required = true)
          @PathVariable(name = "id")
          Long id) {

    var response = tripService.getById(id);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 3)
  @Operation(summary = "Update trips by id", description = "Update trips details")
  @PutMapping("/{id}")
  public ResponseEntity<BaseResponse<TripResponseDTO>> update(
      @Parameter(example = "1", description = "Trips ID", required = true)
          @PathVariable(name = "id")
          Long id,
      @Valid @RequestBody TripUpdateRequestDTO request) {

    var response = tripService.update(id, request);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 4)
  @Operation(summary = "Delete trips by id", description = "Soft delete trips")
  @DeleteMapping("/{id}")
  public ResponseEntity<BaseResponse<Void>> delete(
      @Parameter(example = "1", description = "Trips ID", required = true)
          @PathVariable(name = "id")
          Long id) {

    var response = tripService.delete(id);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 5)
  @Operation(
      summary = "Bulk create operator trips",
      description = "Create multiple trips for an operator")
  @PostMapping("/bulk-create")
  public ResponseEntity<BaseResponse<List<TripResponseDTO>>> bulkCreateTrips(
      @Valid @RequestBody TripBulkCreateRequestDTO request) {
    var response = tripService.bulkCreate(request);
    return ResponseEntity.ok(response);
  }
}
