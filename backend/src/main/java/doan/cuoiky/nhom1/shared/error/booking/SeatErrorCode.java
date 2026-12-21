package doan.cuoiky.nhom1.shared.error.booking;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum SeatErrorCode {

  // ===================== GENERAL =====================
  SEAT_NOT_FOUND("SEAT.001", HttpStatus.NOT_FOUND, "Seat not found"),

  // ===================== HOLD / BOOKING =====================
  SEAT_NOT_AVAILABLE("SEAT.002", HttpStatus.BAD_REQUEST, "Seat is not available"),

  SEAT_NOT_HELD("SEAT.003", HttpStatus.BAD_REQUEST, "Seat is not held or not owned by user"),

  SEAT_ALREADY_BOOKED("SEAT.004", HttpStatus.CONFLICT, "Seat already booked"),

  SEAT_HOLD_EXPIRED("SEAT.005", HttpStatus.BAD_REQUEST, "Seat hold has expired"),

  SEAT_NOT_HELD_BY_YOU("SEAT.006", HttpStatus.BAD_REQUEST, "Seat hold held by you"),
  ;

  private final AbstractErrorCode delegate;

  SeatErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
