package doan.cuoiky.nhom1.shared.error.auth;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum AuthErrorCode {

  // ===================== AUTH GENERAL =====================
  AUTH_LOGIN_FAILED("AUTH.001", HttpStatus.UNAUTHORIZED, "Login failed"),

  AUTH_INVALID_INFO("AUTH.002", HttpStatus.UNAUTHORIZED, "Invalid email or password"),

  AUTH_INACTIVE_USER("AUTH.003", HttpStatus.FORBIDDEN, "User is inactive or deleted"),

  AUTH_INVALID_TOKEN("AUTH.004", HttpStatus.BAD_REQUEST, "Invalid token"),

  AUTH_EXPIRED_TOKEN("AUTH.005", HttpStatus.UNAUTHORIZED, "Token has expired"),

  AUTH_EXPIRED_REVOKED_TOKEN("AUTH.006", HttpStatus.UNAUTHORIZED, "Token is expired or revoked"),

  UNAUTHORIZED_ERROR("AUTH.007", HttpStatus.UNAUTHORIZED, "Unauthorized"),

  // ===================== EMAIL =====================
  AUTH_EMAIL_NOT_VERIFIED("AUTH.010", HttpStatus.FORBIDDEN, "Email is not verified"),

  AUTH_PROVIDER_EMAIL_NOT_VERIFIED(
      "AUTH.015", HttpStatus.FORBIDDEN, "Email from authentication provider is not verified"),

  // ===================== PASSWORD =====================
  PASSWORD_NOT_MATCH("AUTH.011", HttpStatus.BAD_REQUEST, "Password does not match"),

  AUTH_INVALID_PASSWORD_CONFIRM(
      "AUTH.012", HttpStatus.BAD_REQUEST, "Password confirmation does not match"),

  AUTH_INVALID_PASSWORD_SAME(
      "AUTH.013", HttpStatus.BAD_REQUEST, "New password must be different from old password"),

  AUTH_INVALID_RESET_TOKEN("AUTH.014", HttpStatus.BAD_REQUEST, "Invalid password reset token"),

  // ===================== OTP / PHONE =====================
  INVALID_OTP("AUTH.020", HttpStatus.BAD_REQUEST, "Invalid OTP code"),

  PHONE_NUMBER_BLOCKED(
      "AUTH.021", HttpStatus.TOO_MANY_REQUESTS, "Phone number is temporarily blocked"),

  // ===================== SOCIAL LOGIN =====================
  AUTH_PROVIDER_CONNECTION_ERROR(
      "AUTH.030", HttpStatus.BAD_GATEWAY, "Failed to connect to authentication provider"),

  AUTH_INVALID("AUTH.031", HttpStatus.BAD_REQUEST, "Invalid authentication"),

  AUTH_INVALID_OLD_PASSWORD("AUTH.032", HttpStatus.BAD_REQUEST, "Invalid old password"),

  // ===================== CAPTCHA =====================
  CAPTCHA_REQUIRED("AUTH.040", HttpStatus.FORBIDDEN, "Captcha is required"),

  CAPTCHA_INVALID("AUTH.041", HttpStatus.BAD_REQUEST, "Captcha is invalid or expired"),

  CAPTCHA_UNAVAILABLE("AUTH.042", HttpStatus.SERVICE_UNAVAILABLE, "Captcha service is unavailable"),
  ;

  private final AbstractErrorCode delegate;

  AuthErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
