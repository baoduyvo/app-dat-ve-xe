package doan.cuoiky.nhom1.controllers.operator;

import doan.cuoiky.nhom1.dao.entities.group4.SeatLayoutTemplate;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatReponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.vehicle.VehicleReponseDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleUpdateRequestDTO;
import doan.cuoiky.nhom1.services.seat.SeatService;
import doan.cuoiky.nhom1.services.vehicle.VehicleService;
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
@RequestMapping("/api/v1/vehicles")
@RequiredArgsConstructor
@Tag(name = "Operator - Vehicle Management", description = "Operators Vehicle API")
public class VehicleController {

  private final VehicleService vehicleService;
  private final SeatService seatService;

  @ApiOrder(value = 1)
  @PostMapping("")
  public ResponseEntity<BaseResponse<VehicleReponseDTO>> create(
      @Valid @RequestBody VehicleCreateRequestDTO request) {
    var reponse = vehicleService.create(request);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 2)
  @Operation(summary = "Get vehicle by id", description = "Return vehicle details")
  @GetMapping("/{id}")
  public ResponseEntity<BaseResponse<VehicleReponseDTO>> getById(
      @Parameter(example = "1", description = "Vehicle ID", required = true)
          @PathVariable(name = "id")
          Long id) {
    var reponse = vehicleService.getById(id);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 3)
  @Operation(summary = "Update vehicle by id", description = "Update vehicle details")
  @PutMapping("/{id}")
  public ResponseEntity<BaseResponse<VehicleReponseDTO>> update(
      @Parameter(example = "1", description = "Vehicle ID", required = true)
          @PathVariable(name = "id")
          Long id,
      @Valid @RequestBody VehicleUpdateRequestDTO request) {
    var reponse = vehicleService.update(id, request);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 4)
  @Operation(summary = "Delete vehicle by id", description = "Soft delete vehicle")
  @DeleteMapping("/{id}")
  public ResponseEntity<BaseResponse<Void>> delete(
      @Parameter(example = "1", description = "Vehicle ID", required = true)
          @PathVariable(name = "id")
          Long id) {
    var reponse = vehicleService.delete(id);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 5)
  @Operation(summary = "Get options for vehicle", description = "Return options")
  @GetMapping("/options")
  public ResponseEntity<BaseResponse<List<SeatLayoutTemplate>>> options() {
    var reponse = vehicleService.options();
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 6)
  @Operation(summary = "Get Seats by id", description = "Return seats details")
  @GetMapping("/{id}/seats")
  public ResponseEntity<BaseResponse<List<SeatReponseDTO>>> seats(
      @Parameter(example = "1", description = "Vehicle ID", required = true)
          @PathVariable(name = "id")
          Long id) {
    var reponse = seatService.getListSeatsByVehicleId(id);
    return ResponseEntity.ok(reponse);
  }
}
