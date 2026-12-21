package doan.cuoiky.nhom1.shared.error.operator;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum OperatorSettingErrorCode {

  // ===================== OPERATOR SETTING ERRORS =====================
  OPERATOR_SETTING_NOT_FOUND("OPS.001", HttpStatus.NOT_FOUND, "Operator setting not found"),

  OPERATOR_SETTING_ALREADY_ACTIVE(
      "OPS.002", HttpStatus.BAD_REQUEST, "Operator setting is already active"),

  OPERATOR_SETTING_INACTIVE("OPS.003", HttpStatus.BAD_REQUEST, "Operator setting is inactive"),

  OPERATOR_SETTING_ALREADY_DELETED(
      "OPS.004", HttpStatus.BAD_REQUEST, "Operator setting has already been deleted"),

  OPERATOR_SETTING_DUPLICATE(
      "OPS.005",
      HttpStatus.CONFLICT,
      "Operator setting with the same configuration already exists");

  private final AbstractErrorCode delegate;

  OperatorSettingErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
