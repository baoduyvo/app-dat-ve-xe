package doan.cuoiky.nhom1.shared.temp;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum CouponErrorCode {
  COUPON_NOT_FOUND("COUPON.001", HttpStatus.NOT_FOUND, "Coupon not found"),

  COUPON_EXPIRED("COUPON.003", HttpStatus.CONFLICT, "Coupon expired"),

  COUPON_ALREADY_USED("COUPON.005", HttpStatus.CONFLICT, "Coupon already used");

  private final AbstractErrorCode delegate;

  CouponErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
