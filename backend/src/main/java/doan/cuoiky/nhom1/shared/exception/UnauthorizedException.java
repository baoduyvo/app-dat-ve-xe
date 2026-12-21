package doan.cuoiky.nhom1.shared.exception;

import doan.cuoiky.nhom1.shared.error.common.CommonErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class UnauthorizedException extends RuntimeException {

  private final String errorCode;
  private final HttpStatus status;

  public UnauthorizedException() {
    super(CommonErrorCode.UNAUTHORIZED_ERROR.get().getMessage());
    this.errorCode = CommonErrorCode.UNAUTHORIZED_ERROR.get().getCode();
    this.status = CommonErrorCode.UNAUTHORIZED_ERROR.get().getStatus();
  }

  public UnauthorizedException(String message) {
    super(message);
    this.errorCode = CommonErrorCode.UNAUTHORIZED_ERROR.get().getCode();
    this.status = CommonErrorCode.UNAUTHORIZED_ERROR.get().getStatus();
  }
}
