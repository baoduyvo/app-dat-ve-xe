package doan.cuoiky.nhom1.shared.exception;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.shared.error.booking.SeatErrorCode;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

class GlobalExceptionHandlingTest {
  private final GlobalExceptionHandling handler = new GlobalExceptionHandling();

  @Test
  void unexpectedErrorIs500() {
    assertResponse(
        handler.handleInternalServerErrorException(new IllegalStateException("hong")), 500, "hong");
  }

  @Test
  void businessErrorUsesItsOwnCode() {
    var code = SeatErrorCode.SEAT_NOT_AVAILABLE.get();
    var response = handler.handleBusiness(new BusinessException(code));
    assertResponse(response, code.getStatus().value(), code.getMessage());
    assertThat(response.getBody().getErrorCode()).isEqualTo(code.getCode());
  }

  @Test
  void typedExceptionsMapToHttpStatus() {
    assertResponse(handler.handleBadRequestException(new BadRequestException("m")), 400, "m");
    assertResponse(handler.handleNotFoundException(new NotFoundException("m")), 404, "m");
    assertResponse(
        handler.handleResourceConflictException(new ResourceConflictException("m")), 409, "m");
    assertResponse(handler.handleUnauthorizedException(new UnauthorizedException("m")), 401, "m");
    assertResponse(handler.handleForbiddenException(new ForbiddenException("m")), 403, "m");
  }

  @Test
  void typedExceptionsHaveDefaultMessage() {
    assertThat(
            List.of(
                new BadRequestException(),
                new NotFoundException(),
                new ResourceConflictException(),
                new UnauthorizedException(),
                new ForbiddenException()))
        .allSatisfy(e -> assertThat(e.getMessage()).isNotBlank());
  }

  @Test
  void validationErrorListsEachField() throws Exception {
    var binding = new BeanPropertyBindingResult(new Object(), "request");
    binding.addError(new FieldError("request", "email", "email sai"));
    binding.addError(new ObjectError("request", "loi chung"));
    var parameter = new MethodParameter(Object.class.getMethod("equals", Object.class), 0);

    var response =
        handler.handleValidation(new MethodArgumentNotValidException(parameter, binding));

    assertThat(response.getStatusCode().value()).isEqualTo(400);
    assertThat(response.getBody().getErrors())
        .extracting("field", "message")
        .containsExactly(
            org.assertj.core.groups.Tuple.tuple("email", "email sai"),
            org.assertj.core.groups.Tuple.tuple("", "loi chung"));
  }

  private static void assertResponse(
      ResponseEntity<BaseResponse<Void>> response, int status, String message) {
    assertThat(response.getStatusCode().value()).isEqualTo(status);
    assertThat(response.getBody().getStatus()).isEqualTo(status);
    assertThat(response.getBody().getMessage()).isEqualTo(message);
  }
}
