package doan.cuoiky.nhom1.shared.error.common;

import org.springframework.http.HttpStatus;

public enum EmailErrorCode {
  EMAIL_SEND_FAILED("EMAIL.001", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to send email"),

  EMAIL_TEMPLATE_NOT_FOUND(
      "EMAIL.002", HttpStatus.INTERNAL_SERVER_ERROR, "Email template not found"),

  EMAIL_INVALID_RECIPIENT("EMAIL.003", HttpStatus.BAD_REQUEST, "Invalid email recipient"),

  EMAIL_SMTP_CONNECTION_FAILED(
      "EMAIL.004", HttpStatus.SERVICE_UNAVAILABLE, "Failed to connect to email server"),

  EMAIL_CONFIGURATION_ERROR(
      "EMAIL.005", HttpStatus.INTERNAL_SERVER_ERROR, "Email configuration error"),

  EMAIL_ASYNC_EXECUTION_FAILED(
      "EMAIL.006", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to execute async email task");

  private final AbstractErrorCode delegate;

  EmailErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
