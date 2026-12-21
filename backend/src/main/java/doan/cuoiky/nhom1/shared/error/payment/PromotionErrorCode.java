package doan.cuoiky.nhom1.shared.error.payment;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum PromotionErrorCode {

  // ===================== PROMOTION ERRORS =====================
  PROMOTION_NOT_FOUND("PROMO.001", HttpStatus.NOT_FOUND, "Promotion not found"),
  PROMOTION_EXPIRED("PROMO.002", HttpStatus.BAD_REQUEST, "Promotion has expired"),
  PROMOTION_NOT_STARTED("PROMO.003", HttpStatus.BAD_REQUEST, "Promotion has not started yet"),
  PROMOTION_LIMIT_REACHED("PROMO.004", HttpStatus.BAD_REQUEST, "Promotion usage limit reached"),
  PROMOTION_USER_LIMIT_REACHED(
      "PROMO.005", HttpStatus.BAD_REQUEST, "User has reached promotion usage limit"),
  PROMOTION_MIN_AMOUNT_NOT_MET(
      "PROMO.006", HttpStatus.BAD_REQUEST, "Order amount does not meet minimum requirement"),
  PROMOTION_NOT_APPLICABLE(
      "PROMO.007", HttpStatus.BAD_REQUEST, "Promotion not applicable to this route/operator"),
  PROMOTION_INACTIVE("PROMO.008", HttpStatus.BAD_REQUEST, "Promotion is not active");

  private final AbstractErrorCode delegate;

  PromotionErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
