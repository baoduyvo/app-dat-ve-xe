package doan.cuoiky.nhom1.facade.promotion;

import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.promotion;
import static doan.cuoiky.nhom1.support.TestFixtures.trip;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.promotion.PromotionMapper;
import doan.cuoiky.nhom1.dtos.request.promotion.ValidatePromotionRequestDTO;
import doan.cuoiky.nhom1.services.promotion.PromotionService;
import doan.cuoiky.nhom1.services.trip.TripService;
import doan.cuoiky.nhom1.shared.error.payment.PromotionErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.PromotionValidator;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

class PromotionFacadeImplTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock PromotionValidator validator;
  @Mock PromotionService promotionService;
  @Mock TripService tripService;
  @Spy PromotionMapper promotionMapper = Mappers.getMapper(PromotionMapper.class);
  @InjectMocks PromotionFacadeImpl facade;

  private final User user = user(1, "a@test.vn");
  private final ValidatePromotionRequestDTO request =
      new ValidatePromotionRequestDTO("SALE10", 5L, 400000.0);

  @BeforeEach
  void setUp() {
    loginAs(facade, userRepository, user);
    lenient().when(tripService.getTripOrThrow(5L)).thenReturn(trip(5, inHours(24)));
  }

  @Test
  void activePromotions() {
    when(promotionService.getActivePromotions()).thenReturn(List.of(promotion()));
    assertThat(facade.getActivePromotions().getData()).extracting("code").containsExactly("SALE10");
  }

  @Test
  void validCodeShowsFinalAmount() {
    Promotion promo = promotion();
    when(validator.validatePromotionCode("SALE10", user, 10L, 20L)).thenReturn(promo);
    when(promotionService.calculateDiscount(eq(promo), any())).thenReturn(new BigDecimal("40000"));
    var data = facade.validatePromotion(request).getData();
    assertThat(data.isValid()).isTrue();
    assertThat(data.getFinalAmount()).isEqualByComparingTo("360000");
  }

  @Test
  void invalidCodeIsReportedNotThrown() {
    var error = PromotionErrorCode.PROMOTION_EXPIRED.get();
    when(validator.validatePromotionCode("SALE10", user, 10L, 20L))
        .thenThrow(new BusinessException(error));
    var response = facade.validatePromotion(request);
    assertThat(response.getStatus()).isEqualTo(400);
    assertThat(response.getData().isValid()).isFalse();
    assertThat(response.getData().getMessage()).isEqualTo(error.getMessage());
  }
}
