package doan.cuoiky.nhom1.shared.error.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode()
@Data
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiValidationError<T> implements ApiSubError {

  private String field;

  private T rejectedValue;

  private String message;

  public ApiValidationError(String field, String message) {
    this.field = field;
    this.message = message;
  }
}
