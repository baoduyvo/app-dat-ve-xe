package doan.cuoiky.nhom1.shared.exception;

import doan.cuoiky.nhom1.shared.error.common.CommonErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BadRequestException extends RuntimeException {

  private final String errorCode;
  private final HttpStatus status;

  public BadRequestException() {
    super(CommonErrorCode.VALIDATION_ERROR.get().getMessage());
    this.errorCode = CommonErrorCode.VALIDATION_ERROR.get().getCode();
    this.status = CommonErrorCode.VALIDATION_ERROR.get().getStatus();
  }

  public BadRequestException(String message) {
    super(message);
    this.errorCode = CommonErrorCode.VALIDATION_ERROR.get().getCode();
    this.status = CommonErrorCode.VALIDATION_ERROR.get().getStatus();
  }
}
