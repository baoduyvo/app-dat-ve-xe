package doan.cuoiky.nhom1.shared.error.common;

import org.springframework.http.HttpStatus;

public enum CommonErrorCode {
  VALIDATION_ERROR("COMMON.001", HttpStatus.BAD_REQUEST, "Validation error"),

  UNAUTHORIZED_ERROR("COMMON.002", HttpStatus.UNAUTHORIZED, "Unauthorized"),

  FORBIDDEN_ERROR("COMMON.003", HttpStatus.FORBIDDEN, "Forbidden"),

  INTERNAL_SERVER_ERROR("COMMON.004", HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error"),

  NOT_FOUND_ERROR("COMMON.005", HttpStatus.NOT_FOUND, "Not found error"),

  CONFLICT_ERROR("COMMON.006", HttpStatus.CONFLICT, "Conflict error");

  private final AbstractErrorCode delegate;

  CommonErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
