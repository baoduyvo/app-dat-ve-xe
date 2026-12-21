package doan.cuoiky.nhom1.validator;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.promotion;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import doan.cuoiky.nhom1.dao.repositories.PromotionRepository;
import doan.cuoiky.nhom1.shared.error.payment.PromotionErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class PromotionValidatorTest extends MockitoTestBase {
  private static final long ROUTE_ID = 10L;
  private static final long OPERATOR_ID = 20L;

  @Mock PromotionRepository promotionRepository;
  @InjectMocks PromotionValidator validator;

  private final User user = user(1, "client@test.vn");

  @Test
  void returnsValidPromotion() {
    Promotion promo = promotion();
    assertThat(validate(promo)).isSameAs(promo);
  }

  @Test
  void unknownCode() {
    assertBusinessError(
        PromotionErrorCode.PROMOTION_NOT_FOUND.get(),
        () -> validator.validatePromotionCode("XXX", user, ROUTE_ID, OPERATOR_ID));
  }

  @Test
  void inactive() {
    Promotion promo = promotion();
    promo.setActive(false);
    assertRejected(PromotionErrorCode.PROMOTION_INACTIVE, promo);
  }

  @Test
  void notStarted() {
    Promotion promo = promotion();
    promo.setValidFrom(inHours(1));
    assertRejected(PromotionErrorCode.PROMOTION_NOT_STARTED, promo);
  }

  @Test
  void expired() {
    Promotion promo = promotion();
    promo.setValidTo(inHours(-1));
    assertRejected(PromotionErrorCode.PROMOTION_EXPIRED, promo);
  }

  @ParameterizedTest
  @CsvSource({"9,true", "10,false", "11,false"})
  void usageLimit(int used, boolean accepted) {
    Promotion promo = promotion();
    promo.setUsageLimit(10);
    promo.setUsedCount(used);
    if (accepted) {
      assertThat(validate(promo)).isSameAs(promo);
    } else {
      assertRejected(PromotionErrorCode.PROMOTION_LIMIT_REACHED, promo);
    }
  }

  @ParameterizedTest
  @CsvSource({"1,true", "2,false"})
  void perUserLimit(long used, boolean accepted) {
    Promotion promo = promotion();
    promo.setPerUserLimit(2);
    when(promotionRepository.countUserUsage(30L, 1L)).thenReturn(used);
    if (accepted) {
      assertThat(validate(promo)).isSameAs(promo);
    } else {
      assertRejected(PromotionErrorCode.PROMOTION_USER_LIMIT_REACHED, promo);
    }
  }

  @Test
  void onlyForSelectedRoutes() {
    Promotion promo = promotion();
    promo.setApplicableRoutes(List.of(ROUTE_ID));
    assertThat(validate(promo)).isSameAs(promo);
    promo.setApplicableRoutes(List.of(99L));
    assertRejected(PromotionErrorCode.PROMOTION_NOT_APPLICABLE, promo);
  }

  @Test
  void onlyForSelectedOperators() {
    Promotion promo = promotion();
    promo.setApplicableOperators(List.of(OPERATOR_ID));
    assertThat(validate(promo)).isSameAs(promo);
    promo.setApplicableOperators(List.of(99L));
    assertRejected(PromotionErrorCode.PROMOTION_NOT_APPLICABLE, promo);
  }

  @Test
  void emptyRouteAndOperatorListsMeanNoRestriction() {
    Promotion promo = promotion();
    promo.setApplicableRoutes(List.of());
    promo.setApplicableOperators(List.of());
    assertThat(validate(promo)).isSameAs(promo);
  }

  private Promotion validate(Promotion promo) {
    when(promotionRepository.findByCodeAndActiveTrue("SALE10")).thenReturn(Optional.of(promo));
    return validator.validatePromotionCode("SALE10", user, ROUTE_ID, OPERATOR_ID);
  }

  private void assertRejected(PromotionErrorCode expected, Promotion promo) {
    assertBusinessError(expected.get(), () -> validate(promo));
  }
}
