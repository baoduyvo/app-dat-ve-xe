package doan.cuoiky.nhom1.facade.promotion;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.promotion.PromotionMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.promotion.PromotionResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.promotion.ValidatePromotionResponseDTO;
import doan.cuoiky.nhom1.dtos.request.promotion.ValidatePromotionRequestDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.services.promotion.PromotionService;
import doan.cuoiky.nhom1.services.trip.TripService;
import doan.cuoiky.nhom1.validator.PromotionValidator;
import java.math.BigDecimal;
import java.util.List;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionFacadeImpl extends BaseFacade implements PromotionFacade {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final PromotionValidator promotionValidator;
  private final PromotionService promotionService;

  private final TripService tripService;
  private final PromotionMapper promotionMapper;

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<List<PromotionResponseDTO>> getActivePromotions() {

    List<Promotion> promotions = promotionService.getActivePromotions();
    List<PromotionResponseDTO> dtos =
        promotions.stream().map(promotionMapper::toPromotionResponseDTO).toList();

    return BaseResponse.<List<PromotionResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message("Active promotions retrieved successfully")
        .data(dtos)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<ValidatePromotionResponseDTO> validatePromotion(
      ValidatePromotionRequestDTO request) {
    try {
      User user = getCurrentUser();
      Trip trip = tripService.getTripOrThrow(request.getTripId());

      Long routeId = trip.getRoute().getId();
      Long operatorId = trip.getOperator().getId();

      // Validate promotion
      Promotion promo =
          promotionValidator.validatePromotionCode(request.getCode(), user, routeId, operatorId);

      BigDecimal subtotal = BigDecimal.valueOf(request.getSubtotal());
      BigDecimal discount = promotionService.calculateDiscount(promo, subtotal);
      BigDecimal finalAmount = subtotal.subtract(discount);

      ValidatePromotionResponseDTO data =
          ValidatePromotionResponseDTO.builder()
              .valid(true)
              .code(promo.getCode())
              .description(promo.getDescription())
              .discountAmount(discount)
              .finalAmount(finalAmount)
              .message("Promotion applied successfully")
              .build();

      return BaseResponse.<ValidatePromotionResponseDTO>builder()
          .status(HttpStatus.OK.value())
          .message("Promotion is valid")
          .data(data)
          .build();

    } catch (Exception e) {
      log.error("Promotion validation failed: {}", e.getMessage());

      ValidatePromotionResponseDTO data =
          ValidatePromotionResponseDTO.builder()
              .valid(false)
              .code(request.getCode())
              .message(e.getMessage())
              .build();

      return BaseResponse.<ValidatePromotionResponseDTO>builder()
          .status(HttpStatus.BAD_REQUEST.value())
          .message("Promotion validation failed")
          .data(data)
          .build();
    }
  }
}
