package doan.cuoiky.nhom1.controllers.admin;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.points.DropoffPointReponseDTO;
import doan.cuoiky.nhom1.dtos.request.points.DropoffUpdateRequestDTO;
import doan.cuoiky.nhom1.services.points.DropoffPointService;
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
@RequestMapping("/api/v1/drop-off-points")
@RequiredArgsConstructor
@Tag(name = "Admin - Drop Off management", description = "Admin Drop Off API")
public class DropoffController {

  private final DropoffPointService dropoffPointService;

  @Operation(summary = "Get drop off point by id", description = "Return drop off point details")
  @GetMapping("/{id}")
  public ResponseEntity<BaseResponse<DropoffPointReponseDTO>> getById(
      @Parameter(example = "1", description = "Drop Off ID", required = true)
          @PathVariable(name = "id")
          Integer id) {
    var reponse = dropoffPointService.getById(id);
    return ResponseEntity.ok(reponse);
  }

  @Operation(summary = "Get drop off point by id", description = "Return drop off point details")
  @PutMapping("/{id}")
  public ResponseEntity<BaseResponse<DropoffPointReponseDTO>> update(
      @Parameter(example = "1", description = "Pickup Point ID", required = true)
          @PathVariable(name = "id")
          Integer id,
      @Valid @RequestBody DropoffUpdateRequestDTO request) {
    var reponse = dropoffPointService.update(id, request);
    return ResponseEntity.ok(reponse);
  }

  @Operation(
      summary = "Delete drop off point by id",
      description = "Soft delete drop off point by id")
  @DeleteMapping("/{id}")
  public ResponseEntity<BaseResponse<Void>> delete(
      @Parameter(example = "1", description = "DropOff Point ID", required = true) @PathVariable
          Integer id) {
    var reponse = dropoffPointService.delete(id);
    return ResponseEntity.ok(reponse);
  }
}
