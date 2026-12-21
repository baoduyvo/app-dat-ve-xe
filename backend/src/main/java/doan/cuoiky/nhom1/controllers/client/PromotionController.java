package doan.cuoiky.nhom1.controllers.client;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.promotion.PromotionResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.promotion.ValidatePromotionResponseDTO;
import doan.cuoiky.nhom1.dtos.request.promotion.ValidatePromotionRequestDTO;
import doan.cuoiky.nhom1.facade.promotion.PromotionFacade;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/promotions")
@RequiredArgsConstructor
@Tag(name = "Client - Promotion Management", description = "APIs for promotion codes")
public class PromotionController {

  private final PromotionFacade promotionFacade;

  @ApiOrder(value = 1)
  @Operation(summary = "Get active promotions", description = "Get list of active promotions")
  @GetMapping("/active")
  public ResponseEntity<BaseResponse<List<PromotionResponseDTO>>> getActivePromotions() {

    BaseResponse<List<PromotionResponseDTO>> response = promotionFacade.getActivePromotions();
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 2)
  @Operation(summary = "Validate promotion code", description = "Validate and calculate discount")
  @PostMapping("/validate")
  public ResponseEntity<BaseResponse<ValidatePromotionResponseDTO>> validatePromotion(
      @Valid @RequestBody ValidatePromotionRequestDTO request) {

    BaseResponse<ValidatePromotionResponseDTO> response =
        promotionFacade.validatePromotion(request);
    return ResponseEntity.ok(response);
  }
}
