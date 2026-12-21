package doan.cuoiky.nhom1.controllers.admin;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('ADMIN')")
@RestController
@RequestMapping("/api/v1/admin/operators")
@RequiredArgsConstructor
@Tag(name = "Admin - Operator management", description = "Admin Operator API")
public class AdminOperatorController {

  private final OperatorService operatorService;

  @ApiOrder(value = 1)
  @Operation(summary = "Get operator by id", description = "Return operator details")
  @PostMapping("/{id}/verify")
  public ResponseEntity<BaseResponse<OperatorResponseDTO>> operatorsIdVerify(
      @Parameter(example = "1", description = "Operator ID", required = true) @PathVariable
          Long id) {
    var reponse = operatorService.updateVerifyOperator(id);
    return ResponseEntity.ok(reponse);
  }
}
