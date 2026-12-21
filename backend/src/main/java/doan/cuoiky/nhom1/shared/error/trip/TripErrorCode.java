package doan.cuoiky.nhom1.shared.error.trip;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum TripErrorCode {

  // ===================== TRIP GENERAL =====================
  TRIP_NOT_FOUND("TRIP.001", HttpStatus.NOT_FOUND, "Trip not found"),

  TRIP_ALREADY_COMPLETED("TRIP.002", HttpStatus.BAD_REQUEST, "Trip has already been completed"),

  TRIP_ALREADY_CANCELLED("TRIP.003", HttpStatus.BAD_REQUEST, "Trip has already been cancelled"),

  TRIP_NOT_STARTED("TRIP.004", HttpStatus.BAD_REQUEST, "Trip has not started yet"),

  TRIP_VEHICLE_NOT_ASSIGNED(
      "TRIP.005", HttpStatus.BAD_REQUEST, "Vehicle is not assigned to this trip"),

  TRIP_OPERATOR_MISMATCH(
      "TRIP.006", HttpStatus.FORBIDDEN, "Operator is not authorized for this trip"),

  TRIP_ALREADY_ASSIGNED("TRIP.007", HttpStatus.BAD_REQUEST, "Trip is already assigned"),

  TRIP_INVALID_STATUS(
      "TRIP.008", HttpStatus.BAD_REQUEST, "Trip status is invalid for this operation");

  private final AbstractErrorCode delegate;

  TripErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
