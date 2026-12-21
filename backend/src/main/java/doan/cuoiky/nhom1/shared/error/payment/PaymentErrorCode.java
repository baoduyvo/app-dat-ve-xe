package doan.cuoiky.nhom1.shared.error.payment;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum PaymentErrorCode {

  // ===================== PAYMENT GENERAL =====================
  PAYMENT_NOT_FOUND("PAYMENT.001", HttpStatus.NOT_FOUND, "Payment not found"),

  INVALID_PAYMENT_AMOUNT("PAYMENT.002", HttpStatus.BAD_REQUEST, "Invalid payment amount"),

  PAYMENT_ALREADY_COMPLETED("PAYMENT.003", HttpStatus.BAD_REQUEST, "Payment already completed"),

  PAYMENT_FAILED("PAYMENT.004", HttpStatus.BAD_REQUEST, "Payment failed"),

  PAYMENT_METHOD_NOT_SUPPORTED(
      "PAYMENT.005", HttpStatus.BAD_REQUEST, "Payment method not supported"),

  PAYMENT_EXPIRED("PAYMENT.006", HttpStatus.BAD_REQUEST, "Payment has expired"),

  PAYMENT_IN_PROGRESS("PAYMENT.007", HttpStatus.BAD_REQUEST, "Payment in progress"),

  PAYMENT_URL_GENERATION_FAILED(
      "PAYMENT.008", HttpStatus.BAD_REQUEST, "Failed to generate payment URL"),

  PAYMENT_PROVIDER_ERROR("PAYMENT.009", HttpStatus.BAD_REQUEST, "Payment provider error"),

  PAYMENT_EXECUTION_FAILED("PAYMENT.010", HttpStatus.BAD_REQUEST, "Payment execution failed"),

  UNSUPPORTED_PAYMENT_METHOD("PAYMENT.011", HttpStatus.BAD_REQUEST, "Unsupported payment method");

  private final AbstractErrorCode delegate;

  PaymentErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
