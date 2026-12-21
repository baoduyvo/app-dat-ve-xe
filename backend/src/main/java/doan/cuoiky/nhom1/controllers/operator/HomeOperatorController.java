package doan.cuoiky.nhom1.controllers.operator;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import doan.cuoiky.nhom1.services.route.RouteService;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@PreAuthorize("hasRole('OPERATOR')")
@RestController
@RequestMapping("/api/v1/operators")
@RequiredArgsConstructor
@Tag(name = "Operator - Home Management", description = "Operators Home API")
public class HomeOperatorController {

  private final OperatorService operatorService;
  private final RouteService routeService;

  @ApiOrder(value = 1)
  @Operation(summary = "Operator Dashboard", description = "Get dashboard operator")
  @GetMapping("/dashboard")
  public ResponseEntity<BaseResponse<OperatorResponseDTO.OperatorRevenueResponseDTO>> dashboard() {
    var reponse = operatorService.getDashboardOverview();
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 2)
  @Operation(summary = "Get list trip", description = "Return list trip")
  @GetMapping("/trips")
  public ResponseEntity<BaseResponse<OperatorResponseDTO.TripsResponse>> trips() {
    var reponse = operatorService.getTrips();
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 3)
  @Operation(summary = "Get list vehicle", description = "Return list vehicle")
  @GetMapping("/vehicles")
  public ResponseEntity<BaseResponse<OperatorResponseDTO.VehiclesResponse>> vehicles() {
    var reponse = operatorService.getVehicles();
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 6)
  @Operation(summary = "List routes", description = "Paginated list of routes")
  @GetMapping("/routes")
  public ResponseEntity<BaseResponse<PaginationResult<RouteReponseDTO>>> routes(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
    var reponse = routeService.list(page, size);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 2)
  @Operation(summary = "Operators Register", description = "Return Operators")
  @PostMapping(value = "/register", consumes = "multipart/form-data")
  public ResponseEntity<BaseResponse<OperatorResponseDTO>> register(
      @Valid @ModelAttribute OperatorCreateRequestDTO request,
      @Parameter(
              description = "File to be uploaded",
              content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE))
          @RequestPart(value = "file")
          MultipartFile file) {
    var reponse = operatorService.register(request, file);
    return ResponseEntity.ok(reponse);
  }
}
