package doan.cuoiky.nhom1.controllers.operator;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.user.BaseUserResponseDTO;
import doan.cuoiky.nhom1.dtos.request.auth.ChangePasswordRequestDTO;
import doan.cuoiky.nhom1.dtos.request.user.ProfileUpdateRequestDTO;
import doan.cuoiky.nhom1.services.user.UserService;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/operator/profile")
@RequiredArgsConstructor
@Tag(name = "Operator - Profile Management", description = "Operator Profile API")
public class OperatorProfileController {

  private final UserService userService;

  @ApiOrder(value = 1)
  @Operation(summary = "profile user", description = "profile account")
  @GetMapping("")
  public ResponseEntity<BaseResponse<BaseUserResponseDTO>> profile() {

    var reponse = userService.getCurrentUserLogin();
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 2)
  @Operation(
      summary = "update profile user infomation",
      description = "update profile account infomation")
  @PutMapping("")
  public ResponseEntity<BaseResponse<BaseUserResponseDTO>> updateProfile(
      @Valid @RequestBody ProfileUpdateRequestDTO request) {

    var reponse = userService.updateProfile(request);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 3)
  @Operation(summary = "update profile user avatar", description = "update profile account avatar")
  @PutMapping(value = "/logo-url", consumes = "multipart/form-data")
  public ResponseEntity<BaseResponse<BaseUserResponseDTO>> updateOperatorLogoUrl(
      @Valid @RequestBody MultipartFile file) {

    var reponse = userService.updateOperatorLogoUrl(file);
    return ResponseEntity.ok(reponse);
  }

  @ApiOrder(value = 4)
  @PutMapping("/change-password")
  @Operation(summary = "Update user password", description = "update password account information")
  public ResponseEntity<BaseResponse<BaseUserResponseDTO>> changePassword(
      @Valid @RequestBody ChangePasswordRequestDTO request) {

    var reponse = userService.changePassword(request);
    return ResponseEntity.ok(reponse);
  }
}
