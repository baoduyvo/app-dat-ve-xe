package doan.cuoiky.nhom1.shared.error.trip;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum RouteErrorCode {

  // ===================== ROUTE GENERAL =====================
  ROUTE_NOT_FOUND("ROUTE.001", HttpStatus.NOT_FOUND, "Route not found"),

  ROUTE_ALREADY_ACTIVE("ROUTE.002", HttpStatus.BAD_REQUEST, "Route is already active"),

  ROUTE_INACTIVE("ROUTE.003", HttpStatus.BAD_REQUEST, "Route is inactive"),

  ROUTE_ALREADY_DELETED("ROUTE.004", HttpStatus.BAD_REQUEST, "Route has already been deleted"),

  ROUTE_DUPLICATE_NAME("ROUTE.005", HttpStatus.CONFLICT, "Route with the same name already exists"),

  ROUTE_INVALID_STATUS(
      "ROUTE.006", HttpStatus.BAD_REQUEST, "Route status is invalid for this operation");

  private final AbstractErrorCode delegate;

  RouteErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
