package doan.cuoiky.nhom1.controllers.admin;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.pagination.HeaderPaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.points.DropoffPointReponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.points.PickupPointReponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.request.points.DropoffCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.route.RouteCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.route.RouteUpdateRequestDTO;
import doan.cuoiky.nhom1.services.points.DropoffPointService;
import doan.cuoiky.nhom1.services.points.PickupPointService;
import doan.cuoiky.nhom1.services.route.RouteService;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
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
@RequestMapping("/api/v1/routes")
@RequiredArgsConstructor
@Tag(name = "Admin - Routes management", description = "Admin Routes API")
public class RouteController {

  private final RouteService routeService;
  private final PickupPointService pickupPointService;
  private final DropoffPointService dropoffPointService;

  @ApiOrder(value = 1)
  @Operation(summary = "create routes", description = "create routes")
  @PostMapping("")
  public ResponseEntity<BaseResponse<RouteReponseDTO>> routes(
      @Valid @RequestBody RouteCreateRequestDTO request) {
    var reponse = routeService.create(request);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 2)
  @Operation(summary = "Get route by id", description = "Return route details")
  @GetMapping("/{id}")
  public ResponseEntity<BaseResponse<RouteReponseDTO>> getById(
      @Parameter(example = "1", description = "Route ID", required = true)
          @PathVariable(name = "id")
          Integer id) {
    var reponse = routeService.getById(id);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 3)
  @Operation(summary = "Update route by id", description = "Update route info")
  @PutMapping("/{id}")
  public ResponseEntity<BaseResponse<RouteReponseDTO>> update(
      @Parameter(example = "1", description = "Route ID", required = true) @PathVariable Integer id,
      @Valid @RequestBody RouteUpdateRequestDTO request) {
    var reponse = routeService.update(id, request);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 4)
  @Operation(summary = "Delete route by id", description = "Soft delete route")
  @DeleteMapping("/{id}")
  public ResponseEntity<BaseResponse<Void>> delete(
      @Parameter(example = "1", description = "Route ID", required = true) @PathVariable
          Integer id) {
    var reponse = routeService.delete(id);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 5)
  @Operation(
      summary = "get list dropoff points by route id",
      description = "get list dropoff points by route id")
  @GetMapping("/{routeId}/drop-off-points")
  public ResponseEntity<
          BaseResponse<HeaderPaginationResult<RouteReponseDTO, DropoffPointReponseDTO>>>
      getDropoffs(
          @Parameter(example = "1", description = "Route ID", required = true)
              @PathVariable("routeId")
              Integer routeId,
          @RequestParam(defaultValue = "0") int page,
          @RequestParam(defaultValue = "10") int size) {
    var reponse = dropoffPointService.list(routeId, page, size);
    return ResponseEntity.ok(reponse);
  }

  @Operation(
      summary = "create dropoff points by route id",
      description = "create dropoff points by route id")
  @PostMapping("/{routeId}/drop-off-points")
  public ResponseEntity<BaseResponse<DropoffPointReponseDTO>> createDropoffs(
      @Parameter(example = "1", description = "Route ID", required = true) @PathVariable("routeId")
          Integer routeId,
      @Valid @RequestBody DropoffCreateRequestDTO request) {
    var reponse = dropoffPointService.create(routeId, request);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 6)
  @Operation(
      summary = "get list pickup points by route id",
      description = "get list pickup points by route id")
  @GetMapping("/{routeId}/pick-up-points")
  public ResponseEntity<
          BaseResponse<HeaderPaginationResult<RouteReponseDTO, PickupPointReponseDTO>>>
      getPickups(
          @Parameter(example = "1", description = "Route ID", required = true)
              @PathVariable("routeId")
              Integer routeId,
          @RequestParam(defaultValue = "0") int page,
          @RequestParam(defaultValue = "10") int size) {
    var reponse = pickupPointService.list(routeId, page, size);
    return ResponseEntity.ok(reponse);
  }

  @Operation(
      summary = "create pickup points by route id",
      description = "create pickup points by route id")
  @PostMapping("/{routeId}/pick-up-points")
  public ResponseEntity<BaseResponse<PickupPointReponseDTO>> createPickups(
      @Parameter(example = "1", description = "Route ID", required = true) @PathVariable("routeId")
          Integer routeId,
      @Valid @RequestBody PickupPointCreateRequestDTO request) {
    var reponse = pickupPointService.create(routeId, request);
    return ResponseEntity.ok(reponse);
  }

  @Operation(summary = "List routes", description = "Paginated list of routes")
  @GetMapping("")
  public ResponseEntity<BaseResponse<PaginationResult<RouteReponseDTO>>> routes(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
    var reponse = routeService.list(page, size);
    return ResponseEntity.ok(reponse);
  }
}
