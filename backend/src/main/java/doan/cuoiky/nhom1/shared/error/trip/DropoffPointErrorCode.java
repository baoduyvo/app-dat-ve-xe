package doan.cuoiky.nhom1.shared.error.trip;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum DropoffPointErrorCode {

  // ===================== DROPOFF POINT ERRORS =====================
  DROP_OFF_POINT_NOT_FOUND("DROP.001", HttpStatus.NOT_FOUND, "Dropoff point not found"),

  DROP_OFF_POINT_ALREADY_EXISTS("DROP.002", HttpStatus.CONFLICT, "Dropoff point already exists"),

  DROP_OFF_POINT_INACTIVE("DROP.003", HttpStatus.FORBIDDEN, "Dropoff point is inactive"),

  DROP_OFF_POINT_ALREADY_DELETED(
      "DROP.004", HttpStatus.BAD_REQUEST, "Dropoff point has already been deleted");

  private final AbstractErrorCode delegate;

  DropoffPointErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
