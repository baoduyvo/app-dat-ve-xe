package doan.cuoiky.nhom1.controllers.admin;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.refund.RefundDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.request.refund.RefundProcessDTO;
import doan.cuoiky.nhom1.facade.refund.RefundFacade;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import doan.cuoiky.nhom1.shared.util.ClientIpUtils;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Hidden
@PreAuthorize("hasRole('ADMIN')")
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/refunds")
@RequiredArgsConstructor
@Tag(name = "Admin - Refund Management", description = "APIs for admin to manage refunds")
public class AdminRefundController {

  private final RefundFacade refundFacade;

  @ApiOrder(value = 1)
  @PostMapping("/{refundId}/process")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Process refund request (approve/reject)")
  public ResponseEntity<BaseResponse<RefundDetailResponseDTO>> processRefund(
      HttpServletRequest request,
      @PathVariable Long refundId,
      @Valid @RequestBody RefundProcessDTO processDTO) {

    String clientIp = ClientIpUtils.getClientIp(request);

    BaseResponse<RefundDetailResponseDTO> response =
        refundFacade.processRefund(refundId, processDTO, clientIp);

    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @ApiOrder(value = 2)
  @GetMapping("/{refundId}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Get refund detail (admin view)")
  public ResponseEntity<BaseResponse<RefundDetailResponseDTO>> getRefundDetail(
      @PathVariable Long refundId) {

    // Admin can view any refund
    BaseResponse<RefundDetailResponseDTO> response = refundFacade.getRefundDetail(refundId);

    return ResponseEntity.status(response.getStatus()).body(response);
  }
}
