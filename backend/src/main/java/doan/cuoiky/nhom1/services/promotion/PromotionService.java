package doan.cuoiky.nhom1.services.promotion;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group7.BookingPromotion;
import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import doan.cuoiky.nhom1.dao.repositories.BookingPromotionRepository;
import doan.cuoiky.nhom1.dao.repositories.PromotionRepository;
import doan.cuoiky.nhom1.shared.enums.payment.DiscountType;
import doan.cuoiky.nhom1.shared.error.payment.PromotionErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.validator.PromotionValidator;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class PromotionService {

  private final PromotionRepository promotionRepo;
  private final BookingPromotionRepository bookingPromotionRepo;
  private final PromotionValidator promotionValidator;

  /** Get all active promotions */
  @Transactional(readOnly = true)
  public List<Promotion> getActivePromotions() {
    return promotionRepo.findActivePromotions(Instant.now());
  }

  /** Calculate discount amount */
  public BigDecimal calculateDiscount(Promotion promo, BigDecimal subtotal) {

    // Check minimum order amount
    if (promo.getMinOrderAmount() != null && subtotal.compareTo(promo.getMinOrderAmount()) < 0) {
      throw new BusinessException(PromotionErrorCode.PROMOTION_MIN_AMOUNT_NOT_MET.get());
    }

    BigDecimal discount;

    if (promo.getDiscountType() == DiscountType.PERCENTAGE) {
      // Percentage discount
      discount =
          subtotal
              .multiply(promo.getDiscountValue())
              .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

      // Apply max discount cap if exists
      if (promo.getMaxDiscountAmount() != null
          && discount.compareTo(promo.getMaxDiscountAmount()) > 0) {
        discount = promo.getMaxDiscountAmount();
      }

    } else {
      // Fixed amount discount
      discount = promo.getDiscountValue();

      // Cannot discount more than subtotal
      if (discount.compareTo(subtotal) > 0) {
        discount = subtotal;
      }
    }

    return discount;
  }

  /** Apply promotion to booking (called during createBooking) */
  @Transactional
  public void applyPromotionToBooking(Booking booking, String promotionCode) {

    // Validate promotion
    Promotion promo =
        promotionValidator.validatePromotionCode(
            promotionCode,
            booking.getUser(),
            booking.getTrip().getRoute().getId(),
            booking.getTrip().getOperator().getId());

    // Calculate discount
    BigDecimal discount = calculateDiscount(promo, booking.getSubtotal());

    // Create booking promotion record
    BookingPromotion bookingPromotion =
        BookingPromotion.builder()
            .booking(booking)
            .promotion(promo)
            .discountAmount(discount)
            .appliedAt(Instant.now())
            .build();

    bookingPromotionRepo.save(bookingPromotion);

    log.info(
        "Applied promotion {} to booking {}, discount: {}",
        promo.getCode(),
        booking.getId(),
        discount);
  }

  /** Consume promotions (called after successful payment) */
  @Transactional
  public void consumePromotions(Booking booking) {
    for (BookingPromotion bp : booking.getBookingPromotions()) {

      Promotion promo = bp.getPromotion();

      int updated = promotionRepo.incrementUsedCountIfAvailable(promo.getId());
      if (updated == 0) {
        throw new BusinessException(PromotionErrorCode.PROMOTION_LIMIT_REACHED.get());
      }

      log.info("Consumed promotion {}, new usage count: {}", promo.getCode(), promo.getUsedCount());
    }
  }
}
