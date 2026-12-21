package doan.cuoiky.nhom1.shared.error.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

@Getter
@Setter
@RequiredArgsConstructor
public abstract class AbstractErrorCode implements ErrorCode {

  protected final String code;
  protected final HttpStatus status;
  protected final String message;

  public ErrorCode withFormattedMessage(Object... args) {
    return new AbstractErrorCode(code, status, String.format(message, args)) {};
  }
}
