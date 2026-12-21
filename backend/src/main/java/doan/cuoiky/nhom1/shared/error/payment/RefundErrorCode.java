package doan.cuoiky.nhom1.shared.error.payment;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum RefundErrorCode {
  REFUND_NOT_FOUND("REFUND.001", HttpStatus.NOT_FOUND, "Refund not found"),

  BOOKING_NOT_CONFIRMED(
      "REFUND.002", HttpStatus.BAD_REQUEST, "Only confirmed bookings can be refunded"),

  BOOKING_ALREADY_CANCELLED(
      "REFUND.003", HttpStatus.BAD_REQUEST, "This booking has already been cancelled"),

  PAYMENT_NOT_COMPLETED(
      "REFUND.004", HttpStatus.BAD_REQUEST, "Only completed payments can be refunded"),

  PAYMENT_ALREADY_REFUNDED(
      "REFUND.005", HttpStatus.BAD_REQUEST, "This payment has already been refunded"),

  REFUND_ALREADY_PENDING(
      "REFUND.006",
      HttpStatus.CONFLICT,
      "There is already a pending refund request for this booking"),

  TRIP_ALREADY_DEPARTED(
      "REFUND.007", HttpStatus.BAD_REQUEST, "Cannot refund after the trip has departed"),

  NO_REFUND_AVAILABLE(
      "REFUND.008",
      HttpStatus.BAD_REQUEST,
      "Cancellation is too close to departure time. No refund available"),

  REFUND_NOT_PENDING("REFUND.009", HttpStatus.BAD_REQUEST, "Only pending refunds can be processed"),

  REFUND_NOT_APPROVED(
      "REFUND.010", HttpStatus.BAD_REQUEST, "Only approved refunds can be completed"),

  VNPAY_REFUND_FAILED(
      "REFUND.011", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to process refund through VNPay");

  private final AbstractErrorCode delegate;

  RefundErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
