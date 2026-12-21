package doan.cuoiky.nhom1.dtos.reponse;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PageableData;
import doan.cuoiky.nhom1.shared.error.common.ApiSubError;
import java.time.LocalDateTime;
import java.util.List;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseResponse<T> {

  @Builder.Default
  @JsonFormat(pattern = "dd/MM/yyyy hh:mm:ss")
  private LocalDateTime timestamp = LocalDateTime.now();

  private Integer status;

  private String message;

  private PageableData pagination;

  private T data;

  private String errorCode;

  private List<ApiSubError> errors;

  /** Success response without data */
  public static <T> BaseResponse<T> success() {
    return BaseResponse.<T>builder().status(200).message("Success").build();
  }

  /** Success response with data */
  public static <T> BaseResponse<T> success(T data) {
    return BaseResponse.<T>builder().status(200).message("Success").data(data).build();
  }

  /** Success response with data and custom message */
  public static <T> BaseResponse<T> success(T data, String message) {
    return BaseResponse.<T>builder().status(200).message(message).data(data).build();
  }

  /** Success response with pagination */
  public static <T> BaseResponse<T> successWithPagination(T data, PageableData pagination) {
    return BaseResponse.<T>builder()
        .status(200)
        .message("Success")
        .data(data)
        .pagination(pagination)
        .build();
  }

  /** Error response with message */
  public static <T> BaseResponse<T> error(String message) {
    return BaseResponse.<T>builder().status(400).message(message).build();
  }

  /** Error response with custom status and message */
  public static <T> BaseResponse<T> error(int status, String message) {
    return BaseResponse.<T>builder().status(status).message(message).build();
  }

  /** Error response with code, message and sub-errors */
  public static <T> BaseResponse<T> error(
      String errorCode, String message, List<ApiSubError> errors) {
    return BaseResponse.<T>builder()
        .status(400)
        .errorCode(errorCode)
        .message(message)
        .errors(errors)
        .build();
  }

  /** Error response with code, custom HTTP status, message, and sub-errors */
  public static <T> BaseResponse<T> error(
      int status, String errorCode, String message, List<ApiSubError> errors) {
    return BaseResponse.<T>builder()
        .status(status)
        .errorCode(errorCode)
        .message(message)
        .errors(errors)
        .build();
  }
}
