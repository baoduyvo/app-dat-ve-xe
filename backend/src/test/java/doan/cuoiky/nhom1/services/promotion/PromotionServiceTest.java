package doan.cuoiky.nhom1.services.promotion;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.promotion;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group7.BookingPromotion;
import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import doan.cuoiky.nhom1.dao.repositories.BookingPromotionRepository;
import doan.cuoiky.nhom1.dao.repositories.PromotionRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.DiscountType;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.payment.PromotionErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.PromotionValidator;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class PromotionServiceTest extends MockitoTestBase {
  @Mock PromotionRepository promotionRepository;
  @Mock BookingPromotionRepository bookingPromotionRepository;
  @Mock PromotionValidator validator;
  @InjectMocks PromotionService service;

  @Test
  void activePromotions() {
    Promotion promo = promotion();
    when(promotionRepository.findActivePromotions(any())).thenReturn(List.of(promo));
    assertThat(service.getActivePromotions()).containsExactly(promo);
  }

  @ParameterizedTest(name = "{0} {1} (toi da {2}) tren don {3} -> giam {4}")
  @CsvSource(
      value = {
        "PERCENTAGE,10,NULL,400000,40000",
        "PERCENTAGE,10,30000,400000,30000",
        "PERCENTAGE,10,50000,400000,40000",
        "FIXED_AMOUNT,50000,NULL,400000,50000",
        "FIXED_AMOUNT,50000,NULL,20000,20000"
      },
      nullValues = "NULL")
  void discount(DiscountType type, BigDecimal value, BigDecimal max, BigDecimal order, String off) {
    Promotion promo = promotion();
    promo.setDiscountType(type);
    promo.setDiscountValue(value);
    promo.setMaxDiscountAmount(max);
    assertThat(service.calculateDiscount(promo, order)).isEqualByComparingTo(off);
  }

  @Test
  void minimumOrderAmount() {
    Promotion promo = promotion();
    promo.setMinOrderAmount(new BigDecimal("200000"));
    assertThat(service.calculateDiscount(promo, new BigDecimal("200000")))
        .isEqualByComparingTo("20000");
    assertBusinessError(
        PromotionErrorCode.PROMOTION_MIN_AMOUNT_NOT_MET.get(),
        () -> service.calculateDiscount(promo, new BigDecimal("199999")));
  }

  @Test
  void applySavesDiscountForBooking() {
    Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
    Promotion promo = promotion();
    when(validator.validatePromotionCode("SALE10", booking.getUser(), 10L, 20L)).thenReturn(promo);
    service.applyPromotionToBooking(booking, "SALE10");
    ArgumentCaptor<BookingPromotion> saved = ArgumentCaptor.forClass(BookingPromotion.class);
    verify(bookingPromotionRepository).save(saved.capture());
    assertThat(saved.getValue().getDiscountAmount()).isEqualByComparingTo("40000");
    assertThat(saved.getValue().getPromotion()).isSameAs(promo);
  }

  @Test
  void consumeIncreasesUsageOrFails() {
    Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);
    booking.getBookingPromotions().add(BookingPromotion.builder().promotion(promotion()).build());
    when(promotionRepository.incrementUsedCountIfAvailable(30L)).thenReturn(1, 0);
    assertThatCode(() -> service.consumePromotions(booking)).doesNotThrowAnyException();
    assertBusinessError(
        PromotionErrorCode.PROMOTION_LIMIT_REACHED.get(), () -> service.consumePromotions(booking));
  }
}
