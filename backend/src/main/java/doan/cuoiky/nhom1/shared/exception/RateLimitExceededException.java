package doan.cuoiky.nhom1.shared.exception;

import doan.cuoiky.nhom1.shared.error.common.CommonErrorCode;
import lombok.Getter;

@Getter
public class RateLimitExceededException extends BusinessException {
  private final long retryAfterSeconds;

  public RateLimitExceededException(long retryAfterSeconds) {
    super(CommonErrorCode.TOO_MANY_REQUESTS.get());
    this.retryAfterSeconds = retryAfterSeconds;
  }
}
