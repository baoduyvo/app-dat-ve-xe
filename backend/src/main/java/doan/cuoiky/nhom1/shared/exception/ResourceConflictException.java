package doan.cuoiky.nhom1.shared.exception;

import doan.cuoiky.nhom1.shared.error.common.CommonErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ResourceConflictException extends RuntimeException {

  private final String errorCode;
  private final HttpStatus status;

  public ResourceConflictException() {
    super(CommonErrorCode.CONFLICT_ERROR.get().getMessage());
    this.errorCode = CommonErrorCode.CONFLICT_ERROR.get().getCode();
    this.status = CommonErrorCode.CONFLICT_ERROR.get().getStatus();
  }

  public ResourceConflictException(String message) {
    super(message);
    this.errorCode = CommonErrorCode.CONFLICT_ERROR.get().getCode();
    this.status = CommonErrorCode.CONFLICT_ERROR.get().getStatus();
  }
}
