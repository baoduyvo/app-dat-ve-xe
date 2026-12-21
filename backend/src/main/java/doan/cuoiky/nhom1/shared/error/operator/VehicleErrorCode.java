package doan.cuoiky.nhom1.shared.error.operator;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum VehicleErrorCode {

  // ===================== GENERAL =====================
  VEHICLE_NOT_FOUND("VEHICLE.001", HttpStatus.NOT_FOUND, "Vehicle not found"),

  VEHICLE_INACTIVE("VEHICLE.002", HttpStatus.BAD_REQUEST, "Vehicle is inactive"),

  VEHICLE_ALREADY_ASSIGNED("VEHICLE.003", HttpStatus.CONFLICT, "Vehicle already assigned"),

  VEHICLE_OPTION_NOT_FOUND("VEHICLE.003", HttpStatus.NOT_FOUND, "Vehicle option not found"),
  ;

  private final AbstractErrorCode delegate;

  VehicleErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
