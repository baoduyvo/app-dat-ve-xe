package doan.cuoiky.nhom1.shared.error.auth;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum UserErrorCode {

  // ===================== GENERAL =====================
  USER_NOT_FOUND("USER.001", HttpStatus.NOT_FOUND, "User not found"),

  // ===================== EMAIL =====================
  EMAIL_NOT_VERIFIED("USER.002", HttpStatus.FORBIDDEN, "Email is not verified"),
  USER_EMAIL_ALREADY_EXISTS("USER.003", HttpStatus.CONFLICT, "Email already exists"),
  USER_EMAIL_ALREADY_VERIFIED("USER.004", HttpStatus.BAD_REQUEST, "Email already verified"),

  // ===================== PHONE =====================
  PHONE_NOT_VERIFIED("USER.005", HttpStatus.FORBIDDEN, "Phone number is not verified"),
  USER_PHONE_NUMBER_ALREADY_EXISTS("USER.006", HttpStatus.CONFLICT, "Phone number already exists"),

  // ===================== ACCOUNT STATUS =====================
  USER_INACTIVE("USER.007", HttpStatus.FORBIDDEN, "User is inactive or deleted"),

  // ===================== PASSWORD =====================
  PASSWORD_INCORRECT("USER.008", HttpStatus.BAD_REQUEST, "Current password is incorrect"),
  PASSWORD_NOT_MATCH("USER.009", HttpStatus.BAD_REQUEST, "Password does not match"),

  // ===================== OTHER =====================
  IS_VERIFIED("USER.010", HttpStatus.BAD_REQUEST, "Account is already verified");

  private final AbstractErrorCode delegate;

  UserErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
