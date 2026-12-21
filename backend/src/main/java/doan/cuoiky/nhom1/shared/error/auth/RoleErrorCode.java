package doan.cuoiky.nhom1.shared.error.auth;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum RoleErrorCode {
  ROLES_NOT_FOUND("ROLE.001", HttpStatus.NOT_FOUND, "One or more roles could not be found"),

  ROLE_NOT_FOUND("ROLE.002", HttpStatus.NOT_FOUND, "Role not found");

  private final AbstractErrorCode delegate;

  RoleErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
