package doan.cuoiky.nhom1.controllers.admin;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.request.user.UserCreateRequestDTO;
import doan.cuoiky.nhom1.services.user.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@Tag(name = "Admin - User management", description = "Admin User API")
public class UserController {

  private final UserService userService;

  @Operation(summary = "create users by role admin", description = "create users by role admin")
  @PostMapping("")
  public ResponseEntity<BaseResponse<Void>> users(
      @Valid @RequestBody UserCreateRequestDTO request) {
    var reponse = userService.create(request);
    return ResponseEntity.ok(reponse);
  }
}
