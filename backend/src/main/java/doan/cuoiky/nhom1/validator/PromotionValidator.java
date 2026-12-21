package doan.cuoiky.nhom1.validator;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import doan.cuoiky.nhom1.dao.repositories.PromotionRepository;
import doan.cuoiky.nhom1.shared.error.payment.PromotionErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class PromotionValidator {

  private final PromotionRepository promotionRepo;

  @Transactional(readOnly = true)
  public Promotion validatePromotionCode(String code, User user, Long routeId, Long operatorId) {

    Promotion promo =
        promotionRepo
            .findByCodeAndActiveTrue(code)
            .orElseThrow(() -> new BusinessException(PromotionErrorCode.PROMOTION_NOT_FOUND.get()));

    Instant now = Instant.now();

    if (!promo.getActive()) {
      throw new BusinessException(PromotionErrorCode.PROMOTION_INACTIVE.get());
    }

    if (now.isBefore(promo.getValidFrom())) {
      throw new BusinessException(PromotionErrorCode.PROMOTION_NOT_STARTED.get());
    }

    if (now.isAfter(promo.getValidTo())) {
      throw new BusinessException(PromotionErrorCode.PROMOTION_EXPIRED.get());
    }

    if (promo.getUsageLimit() != null && promo.getUsedCount() >= promo.getUsageLimit()) {
      throw new BusinessException(PromotionErrorCode.PROMOTION_LIMIT_REACHED.get());
    }

    if (promo.getPerUserLimit() != null) {
      Long userUsageCount = promotionRepo.countUserUsage(promo.getId(), user.getId());
      if (userUsageCount >= promo.getPerUserLimit()) {
        throw new BusinessException(PromotionErrorCode.PROMOTION_USER_LIMIT_REACHED.get());
      }
    }

    if (promo.getApplicableRoutes() != null
        && !promo.getApplicableRoutes().isEmpty()
        && !promo.getApplicableRoutes().contains(routeId)) {
      throw new BusinessException(PromotionErrorCode.PROMOTION_NOT_APPLICABLE.get());
    }

    if (promo.getApplicableOperators() != null
        && !promo.getApplicableOperators().isEmpty()
        && !promo.getApplicableOperators().contains(operatorId)) {
      throw new BusinessException(PromotionErrorCode.PROMOTION_NOT_APPLICABLE.get());
    }

    return promo;
  }
}
