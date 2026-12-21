package doan.cuoiky.nhom1.controllers.admin;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.admin.AdminDashboardOverviewDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PaginationResult;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.user.UserResponseDTO;
import doan.cuoiky.nhom1.facade.home.DashboardFacade;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import doan.cuoiky.nhom1.services.route.RouteService;
import doan.cuoiky.nhom1.services.user.UserService;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin - Home management", description = "Admin Home API")
public class HomeAdminController {

  private final RouteService routeService;
  private final OperatorService operatorService;
  private final UserService userService;
  private final DashboardFacade dashboardFacade;

  @ApiOrder(value = 1)
  @Operation(summary = "admin dashboard", description = "Get admin operator")
  @GetMapping("/dashboard")
  public ResponseEntity<BaseResponse<AdminDashboardOverviewDTO>> dashboard() {
    var reponse = dashboardFacade.getAdminDashboardOverview();
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 2)
  @Operation(summary = "List users", description = "Paginated list of users")
  @GetMapping("/users")
  public ResponseEntity<BaseResponse<PaginationResult<UserResponseDTO.UserRolesResponse>>> users(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
    var reponse = userService.list(page, size);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 3)
  @Operation(summary = "List operators", description = "Paginated list of operators")
  @GetMapping("/operators")
  public ResponseEntity<BaseResponse<PaginationResult<OperatorResponseDTO>>> operators(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
    var reponse = operatorService.list(page, size);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 4)
  @Operation(summary = "List routes", description = "Paginated list of routes")
  @GetMapping("/routes")
  public ResponseEntity<BaseResponse<PaginationResult<RouteReponseDTO>>> routes(
      @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
    var reponse = routeService.list(page, size);
    return ResponseEntity.ok(reponse);
  }
}
