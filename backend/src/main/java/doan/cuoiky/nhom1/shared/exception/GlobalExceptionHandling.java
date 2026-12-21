package doan.cuoiky.nhom1.shared.exception;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import doan.cuoiky.nhom1.shared.error.common.ApiSubError;
import doan.cuoiky.nhom1.shared.error.common.ApiValidationError;
import doan.cuoiky.nhom1.shared.error.common.CommonErrorCode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandling {

  @ExceptionHandler(Exception.class)
  public ResponseEntity<BaseResponse<Void>> handleInternalServerErrorException(Exception ex) {

    return buildErrorResponse(
        CommonErrorCode.INTERNAL_SERVER_ERROR.get().getStatus(),
        CommonErrorCode.INTERNAL_SERVER_ERROR.get().getCode(),
        ex.getMessage());
  }

  @ExceptionHandler(BadRequestException.class)
  public ResponseEntity<BaseResponse<Void>> handleBadRequestException(BadRequestException ex) {

    return buildErrorResponse(ex.getStatus(), ex.getErrorCode(), ex.getMessage());
  }

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<BaseResponse<Void>> handleNotFoundException(NotFoundException ex) {

    return buildErrorResponse(ex.getStatus(), ex.getErrorCode(), ex.getMessage());
  }

  @ExceptionHandler(ResourceConflictException.class)
  public ResponseEntity<BaseResponse<Void>> handleResourceConflictException(
      ResourceConflictException ex) {

    return buildErrorResponse(ex.getStatus(), ex.getErrorCode(), ex.getMessage());
  }

  @ExceptionHandler(UnauthorizedException.class)
  public ResponseEntity<BaseResponse<Void>> handleUnauthorizedException(UnauthorizedException ex) {

    return buildErrorResponse(ex.getStatus(), ex.getErrorCode(), ex.getMessage());
  }

  @ExceptionHandler(ForbiddenException.class)
  public ResponseEntity<BaseResponse<Void>> handleForbiddenException(ForbiddenException ex) {

    return buildErrorResponse(ex.getStatus(), ex.getErrorCode(), ex.getMessage());
  }

  /** Không đủ quyền (@PreAuthorize) */
  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<BaseResponse<Void>> handleAccessDenied(AccessDeniedException ex) {

    return buildErrorResponse(CommonErrorCode.FORBIDDEN_ERROR.get());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<BaseResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {

    final List<ApiSubError> objResult = new ArrayList<>();

    for (var error : ex.getAllErrors()) {
      if (error instanceof FieldError fieldError) {
        objResult.add(
            new ApiValidationError(fieldError.getField(), fieldError.getDefaultMessage()) {});
      } else {
        objResult.add(new ApiValidationError<>("", error.getDefaultMessage()));
      }
    }

    return buildErrorResponse(
        CommonErrorCode.VALIDATION_ERROR.get().getMessage(),
        CommonErrorCode.VALIDATION_ERROR.get().getCode(),
        objResult);
  }

  @ExceptionHandler(RateLimitExceededException.class)
  public ResponseEntity<BaseResponse<Void>> handleRateLimit(RateLimitExceededException ex) {

    var response = buildErrorResponse(ex.getErrorCode());
    return ResponseEntity.status(response.getStatusCode())
        .header(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()))
        .body(response.getBody());
  }

  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<BaseResponse<Void>> handleBusiness(BusinessException ex) {

    return buildErrorResponse(ex.getErrorCode());
  }

  private ResponseEntity<BaseResponse<Void>> buildErrorResponse(
      HttpStatus status, String errorCode, String message) {

    var errResponse =
        BaseResponse.<Void>builder()
            .status(status.value())
            .errorCode(errorCode)
            .message(message)
            .build();

    return ResponseEntity.status(status).body(errResponse);
  }

  private ResponseEntity<BaseResponse<Void>> buildErrorResponse(
      String message, String errorCode, List<ApiSubError> errors) {

    var status = HttpStatus.BAD_REQUEST;

    var errResponse =
        BaseResponse.<Void>builder()
            .status(status.value())
            .message(message)
            .errorCode(errorCode)
            .errors(errors)
            .build();

    return ResponseEntity.status(status).body(errResponse);
  }

  private ResponseEntity<BaseResponse<Void>> buildErrorResponse(AbstractErrorCode errorCode) {

    var errResponse =
        BaseResponse.<Void>builder()
            .status(errorCode.getStatus().value())
            .message(errorCode.getMessage())
            .errorCode(errorCode.getCode())
            .build();

    return ResponseEntity.status(errorCode.getStatus()).body(errResponse);
  }
}
