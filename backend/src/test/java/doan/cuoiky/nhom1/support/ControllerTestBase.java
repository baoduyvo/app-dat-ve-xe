package doan.cuoiky.nhom1.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.shared.exception.GlobalExceptionHandling;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

/**
 * Lớp cha cho test controller: gọi qua HTTP giả lập nên kiểm tra được cả đường dẫn, JSON và
 * validation, còn service bên dưới là mock.
 */
@ExtendWith(MockitoExtension.class)
public abstract class ControllerTestBase {
  protected MockMvc mvc;

  /** Trả về controller cần test. */
  protected abstract Object controller();

  @BeforeEach
  void setUpMvc() {
    mvc =
        MockMvcBuilders.standaloneSetup(controller())
            .setControllerAdvice(new GlobalExceptionHandling())
            .setMessageConverters(jsonConverter())
            .build();
  }

  /** ObjectMapper lấy từ cấu hình của Spring Boot để đọc JSON giống hệt lúc chạy thật. */
  private static MappingJackson2HttpMessageConverter jsonConverter() {
    try (var context = new AnnotationConfigApplicationContext(JacksonAutoConfiguration.class)) {
      return new MappingJackson2HttpMessageConverter(context.getBean(ObjectMapper.class));
    }
  }

  protected static <T> BaseResponse<T> ok() {
    return BaseResponse.<T>builder().status(200).message("ok").build();
  }

  protected static org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder json(
      org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
      String body) {
    return request.contentType(MediaType.APPLICATION_JSON).content(body);
  }
}
