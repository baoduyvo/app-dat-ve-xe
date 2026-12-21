package doan.cuoiky.nhom1.shared.error.booking;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum BookingErrorCode {

  // ===================== GENERAL =====================
  BOOKING_NOT_FOUND("BOOKING.001", HttpStatus.NOT_FOUND, "Booking not found"),

  BOOKING_INACTIVE("BOOKING.002", HttpStatus.BAD_REQUEST, "Booking is inactive"),

  BOOKING_ALREADY_CANCELLED("BOOKING.003", HttpStatus.BAD_REQUEST, "Booking already cancelled"),

  BOOKING_NOT_PAYABLE("BOOKING.004", HttpStatus.BAD_REQUEST, "Booking is not payable"),

  BOOKING_ALREADY_PAID("BOOKING.005", HttpStatus.CONFLICT, "Booking has already been paid"),

  BOOKING_SEAT_SERIALIZATION_FAILED(
      "BOOKING.006", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to serialize seat numbers"),

  BOOKING_NOT_CANCELLABLE("BOOKING.007", HttpStatus.BAD_REQUEST, "Booking is not cancellable"),

  BOOKING_HAS_USED_TICKETS(
      "BOOKING.008", HttpStatus.BAD_REQUEST, "Booking has used tickets and cannot be cancelled"),

  BOOKING_CANCEL_FAILED(
      "BOOKING.009",
      HttpStatus.BAD_REQUEST,
      "Booking cancelled but refund failed. Contact support for refund processing."),

  BOOKING_ACCESS_DENIED(
      "BOOKING.010", HttpStatus.FORBIDDEN, "You don't have permission to access this booking"),
  ;

  private final AbstractErrorCode delegate;

  BookingErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
