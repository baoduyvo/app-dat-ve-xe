package doan.cuoiky.nhom1.shared.exception;

import doan.cuoiky.nhom1.shared.error.common.CommonErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class NotFoundException extends RuntimeException {

  private final String errorCode;
  private final HttpStatus status;

  public NotFoundException() {
    super(CommonErrorCode.NOT_FOUND_ERROR.get().getMessage());
    this.errorCode = CommonErrorCode.NOT_FOUND_ERROR.get().getCode();
    this.status = CommonErrorCode.NOT_FOUND_ERROR.get().getStatus();
  }

  public NotFoundException(String message) {
    super(message);
    this.errorCode = CommonErrorCode.NOT_FOUND_ERROR.get().getCode();
    this.status = CommonErrorCode.NOT_FOUND_ERROR.get().getStatus();
  }
}
