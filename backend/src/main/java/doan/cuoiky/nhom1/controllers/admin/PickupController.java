package doan.cuoiky.nhom1.controllers.admin;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.points.PickupPointReponseDTO;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointUpdateRequestDTO;
import doan.cuoiky.nhom1.services.points.PickupPointService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/v1/pick-up-points")
@RequiredArgsConstructor
@Tag(name = "Admin - Pick Up management", description = "Admin Pick Up API")
public class PickupController {

  private final PickupPointService pickupPointService;

  @Operation(summary = "Get pick up point by id", description = "Return pick up point details")
  @GetMapping("/{id}")
  public ResponseEntity<BaseResponse<PickupPointReponseDTO>> getById(
      @Parameter(example = "1", description = "Pickup Point ID", required = true)
          @PathVariable(name = "id")
          Integer id) {
    var reponse = pickupPointService.getById(id);
    return ResponseEntity.ok(reponse);
  }

  @Operation(summary = "Get pick up point by id", description = "Return pick up point details")
  @PutMapping("/{id}")
  public ResponseEntity<BaseResponse<PickupPointReponseDTO>> update(
      @Parameter(example = "1", description = "Pickup Point ID", required = true)
          @PathVariable(name = "id")
          Integer id,
      @Valid @RequestBody PickupPointUpdateRequestDTO request) {
    var reponse = pickupPointService.update(id, request);
    return ResponseEntity.ok(reponse);
  }

  @Operation(
      summary = "Delete pick up point by id",
      description = "Soft delete pick up point by id")
  @DeleteMapping("/{id}")
  public ResponseEntity<BaseResponse<Void>> delete(
      @Parameter(example = "1", description = "Pickup Point ID", required = true) @PathVariable
          Integer id) {
    var reponse = pickupPointService.delete(id);
    return ResponseEntity.ok(reponse);
  }
}
