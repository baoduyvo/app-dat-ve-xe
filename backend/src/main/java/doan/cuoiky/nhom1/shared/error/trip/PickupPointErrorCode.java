package doan.cuoiky.nhom1.shared.error.trip;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum PickupPointErrorCode {

  // ===================== PICKUP POINT ERRORS =====================
  PICKUP_NOT_FOUND("PICKUP.001", HttpStatus.NOT_FOUND, "Pickup point not found"),

  PICKUP_ALREADY_ACTIVE("PICKUP.002", HttpStatus.BAD_REQUEST, "Pickup point is already active"),

  PICKUP_INACTIVE("PICKUP.003", HttpStatus.BAD_REQUEST, "Pickup point is inactive"),

  PICKUP_ALREADY_DELETED(
      "PICKUP.004", HttpStatus.BAD_REQUEST, "Pickup point has already been deleted"),

  PICKUP_DUPLICATE_NAME(
      "PICKUP.005", HttpStatus.CONFLICT, "Pickup point with the same name already exists"),

  PICKUP_INVALID_ROUTE(
      "PICKUP.006", HttpStatus.BAD_REQUEST, "Pickup point does not belong to a valid route");

  private final AbstractErrorCode delegate;

  PickupPointErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
