package doan.cuoiky.nhom1.controllers.client;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import doan.cuoiky.nhom1.services.route.RouteService;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/client/home")
@RequiredArgsConstructor
@Tag(name = "Client - Home management", description = "Client Home API")
public class HomeClientController {

  private final RouteService routeService;
  private final OperatorService operatorService;

  @ApiOrder(value = 1)
  @Operation(
      summary = "Get provinces popular",
      description = "Get list of provinces popular from routes (searchable)")
  @GetMapping("/provinces-popular")
  public ResponseEntity<BaseResponse<List<RouteReponseDTO.NameProvinceResponse>>>
      getsProvincePopular() {
    var response = routeService.getsProvincePopular();
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 2)
  @Operation(summary = "Get operator by id", description = "Return operator details")
  @GetMapping("/operators/{id}")
  public ResponseEntity<BaseResponse<OperatorResponseDTO>> getOperator(
      @Parameter(example = "1", description = "Operator ID", required = true) @PathVariable
          Long id) {
    var response = operatorService.getById(id);
    return ResponseEntity.ok(response);
  }
}
