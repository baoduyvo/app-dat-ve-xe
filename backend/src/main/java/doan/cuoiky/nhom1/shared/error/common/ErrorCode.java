package doan.cuoiky.nhom1.shared.error.common;

import org.springframework.http.HttpStatus;

public interface ErrorCode {

  String getCode();

  HttpStatus getStatus();

  String getMessage();
}
