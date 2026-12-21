package doan.cuoiky.nhom1.shared.exception;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
  private final transient AbstractErrorCode errorCode;

  public BusinessException(AbstractErrorCode errorCode) {

    super(errorCode.getMessage());
    this.errorCode = errorCode;
  }
}
