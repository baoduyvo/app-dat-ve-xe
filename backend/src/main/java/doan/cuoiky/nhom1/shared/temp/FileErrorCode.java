package doan.cuoiky.nhom1.shared.temp;

import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import org.springframework.http.HttpStatus;

public enum FileErrorCode {
  FILE_TOO_LARGE("FILE.003", HttpStatus.BAD_REQUEST, "File size exceeds the maximum allowed limit"),

  INVALID_FILE_TYPE("FILE.004", HttpStatus.BAD_REQUEST, "Invalid file type"),

  FILE_UPLOAD_FAILED("FILE.005", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload file");

  private final AbstractErrorCode delegate;

  FileErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
