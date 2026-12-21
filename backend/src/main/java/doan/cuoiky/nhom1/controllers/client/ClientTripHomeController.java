package doan.cuoiky.nhom1.controllers.client;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.route.PopularTripResponseDTO;
import doan.cuoiky.nhom1.services.trip.TripService;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/client/trips/home")
@RequiredArgsConstructor
@Tag(name = "Client - Trips", description = "Client trip APIs")
public class ClientTripHomeController {

  private final TripService tripService;

  @ApiOrder(value = 1)
  @Operation(summary = "Get popular routes", description = "Get popular routes based on bookings")
  @GetMapping("/popular")
  public ResponseEntity<BaseResponse<List<PopularTripResponseDTO>>> getPopularRoutes(
      @RequestParam(defaultValue = "5") int limit) {

    BaseResponse<List<PopularTripResponseDTO>> response = tripService.getPopularRoutes(limit);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 2)
  @Operation(summary = "Get featured routes", description = "Get featured routes")
  @GetMapping("/featured")
  public ResponseEntity<BaseResponse<List<PopularTripResponseDTO>>> getFeaturedRoutes(
      @RequestParam(defaultValue = "5") int limit) {

    BaseResponse<List<PopularTripResponseDTO>> response = tripService.getFeaturedRoutes(limit);
    return ResponseEntity.ok(response);
  }
}
