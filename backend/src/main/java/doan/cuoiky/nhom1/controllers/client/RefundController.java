package doan.cuoiky.nhom1.controllers.client;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.refund.RefundDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.request.refund.RefundRequestDTO;
import doan.cuoiky.nhom1.facade.refund.RefundFacade;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/refunds")
@RequiredArgsConstructor
@Tag(name = "Client - Refund Management", description = "APIs for refund requests")
public class RefundController {

  private final RefundFacade refundFacade;

  @ApiOrder(value = 1)
  @PostMapping("/request")
  @Operation(summary = "Request refund for a booking")
  public ResponseEntity<BaseResponse<RefundDetailResponseDTO>> requestRefund(
      @RequestParam Long bookingId, @Valid @RequestBody RefundRequestDTO requestDTO) {

    BaseResponse<RefundDetailResponseDTO> response =
        refundFacade.requestRefund(bookingId, requestDTO);

    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @ApiOrder(value = 2)
  @GetMapping("/{refundId}")
  @Operation(summary = "Get refund detail")
  public ResponseEntity<BaseResponse<RefundDetailResponseDTO>> getRefundDetail(
      @PathVariable Long refundId) {
    BaseResponse<RefundDetailResponseDTO> response = refundFacade.getRefundDetail(refundId);

    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @ApiOrder(value = 3)
  @GetMapping("/booking/{bookingId}")
  @Operation(summary = "Get refunds by booking ID")
  public ResponseEntity<BaseResponse<List<RefundDetailResponseDTO>>> getRefundsByBooking(
      @PathVariable Long bookingId) {

    BaseResponse<List<RefundDetailResponseDTO>> response =
        refundFacade.getRefundsByBooking(bookingId);

    return ResponseEntity.status(response.getStatus()).body(response);
  }

  @ApiOrder(value = 4)
  @GetMapping("/my-refunds")
  @Operation(summary = "Get all refunds for current user")
  public ResponseEntity<BaseResponse<List<RefundDetailResponseDTO>>> getMyRefunds() {

    BaseResponse<List<RefundDetailResponseDTO>> response = refundFacade.getUserRefunds();

    return ResponseEntity.ok(response);
  }
}
