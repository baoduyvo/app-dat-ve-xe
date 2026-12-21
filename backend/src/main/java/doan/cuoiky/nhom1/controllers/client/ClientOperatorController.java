package doan.cuoiky.nhom1.controllers.client;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.vehicle.VehicleReponseDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripBulkCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleCreateRequestDTO;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import doan.cuoiky.nhom1.services.trip.TripService;
import doan.cuoiky.nhom1.services.vehicle.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/client/operators")
@RequiredArgsConstructor
@Tag(name = "Client - Operators Management", description = "Client Operators API")
public class ClientOperatorController {

  private final OperatorService operatorService;
  private final VehicleService vehicleService;
  private final TripService tripService;

  @Operation(summary = "Post Operators Register", description = "Return Operators")
  @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<BaseResponse<OperatorResponseDTO>> register(
      @Valid @ModelAttribute OperatorCreateRequestDTO request,
      @Parameter(
              description = "File to be uploaded",
              content = @Content(mediaType = MediaType.MULTIPART_FORM_DATA_VALUE))
          @RequestPart(value = "file", required = true)
          MultipartFile file) {

    BaseResponse<OperatorResponseDTO> response = operatorService.register(request, file);
    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Post Operators Vehicles", description = "Return Vehicles")
  @PostMapping("/vehicles")
  public ResponseEntity<BaseResponse<VehicleReponseDTO>> vehicles(
      @Valid @RequestBody VehicleCreateRequestDTO request) {

    BaseResponse<VehicleReponseDTO> response = vehicleService.create(request);
    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Post Operators Trips", description = "Return Trips")
  @PostMapping("/trips")
  public ResponseEntity<BaseResponse<TripResponseDTO>> trips(
      @Valid @RequestBody TripCreateRequestDTO request) {

    BaseResponse<TripResponseDTO> response = tripService.create(request);
    return ResponseEntity.ok(response);
  }

  @Operation(
      summary = "Bulk create operator trips",
      description = "Create multiple trips for an operator")
  @PostMapping("/trips/bulk-create")
  public ResponseEntity<BaseResponse<List<TripResponseDTO>>> bulkCreateTrips(
      @Valid @RequestBody TripBulkCreateRequestDTO request) {

    BaseResponse<List<TripResponseDTO>> response = tripService.bulkCreate(request);
    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Operator dashboard", description = "Get dashboard operator")
  @GetMapping("/dashboard")
  public ResponseEntity<BaseResponse<OperatorResponseDTO.OperatorRevenueResponseDTO>> dashboard() {

    BaseResponse<OperatorResponseDTO.OperatorRevenueResponseDTO> response =
        operatorService.getDashboardOverview();
    return ResponseEntity.ok(response);
  }

  @Operation(summary = "Operator bookings", description = "Get bookings operator")
  @GetMapping("/bookings")
  public ResponseEntity<BaseResponse<OperatorResponseDTO.OperatorRevenueResponseDTO>> bookings() {

    BaseResponse<OperatorResponseDTO.OperatorRevenueResponseDTO> response =
        operatorService.getDashboardOverview();
    return ResponseEntity.ok(response);
  }
}
