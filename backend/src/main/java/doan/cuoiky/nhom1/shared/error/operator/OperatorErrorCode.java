package doan.cuoiky.nhom1.shared.error.operator;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum OperatorErrorCode {

  // ===================== OPERATOR ERRORS =====================
  OPERATOR_NOT_FOUND("OPR.001", HttpStatus.NOT_FOUND, "Operator not found"),

  OPERATOR_NAME_EXISTS("OPR.002", HttpStatus.CONFLICT, "Operator name already exists"),

  OPERATOR_SLUG_EXISTS("OPR.003", HttpStatus.CONFLICT, "Operator slug already exists"),

  OPERATOR_USER_NOT_FOUND("OPR.004", HttpStatus.NOT_FOUND, "Operator for this user not found"),

  OPERATOR_INACTIVE("OPR.005", HttpStatus.FORBIDDEN, "Operator is inactive"),

  OPERATOR_ALREADY_VERIFIED("OPR.006", HttpStatus.BAD_REQUEST, "Operator is already verified"),

  OPERATOR_NOT_VERIFIED("OPR.007", HttpStatus.BAD_REQUEST, "Operator is not verified"),

  OPERATOR_ALREADY_DELETED("OPR.008", HttpStatus.BAD_REQUEST, "Operator has already been deleted");

  private final AbstractErrorCode delegate;

  OperatorErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
