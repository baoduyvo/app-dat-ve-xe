package doan.cuoiky.nhom1.shared.error.common;

import org.springframework.http.HttpStatus;

public enum StorageErrorCode {
  UPLOAD_FAILED(
      "STORAGE.001", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to upload file to Cloudinary"),

  DELETE_FAILED(
      "STORAGE.002", HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete file from Cloudinary"),

  INVALID_FILE("STORAGE.003", HttpStatus.BAD_REQUEST, "Invalid file from Cloudinary"),

  FILE_TOO_LARGE("STORAGE.004", HttpStatus.BAD_REQUEST, "File too large"),

  INVALID_IMAGE_TYPE("STORAGE.005", HttpStatus.BAD_REQUEST, "Invalid image type");

  private final AbstractErrorCode delegate;

  StorageErrorCode(String code, HttpStatus status, String message) {
    this.delegate = new AbstractErrorCode(code, status, message) {};
  }

  public AbstractErrorCode get() {
    return delegate;
  }
}
