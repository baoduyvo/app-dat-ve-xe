package doan.cuoiky.nhom1.facade.promotion;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.promotion.PromotionResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.promotion.ValidatePromotionResponseDTO;
import doan.cuoiky.nhom1.dtos.request.promotion.ValidatePromotionRequestDTO;
import java.util.List;

public interface PromotionFacade {

  BaseResponse<List<PromotionResponseDTO>> getActivePromotions();

  BaseResponse<ValidatePromotionResponseDTO> validatePromotion(ValidatePromotionRequestDTO request);
}
