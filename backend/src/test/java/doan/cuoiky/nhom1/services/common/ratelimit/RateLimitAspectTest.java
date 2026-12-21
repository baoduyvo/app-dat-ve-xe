package doan.cuoiky.nhom1.services.common.ratelimit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import doan.cuoiky.nhom1.configs.properties.RateLimitProperties;
import doan.cuoiky.nhom1.controllers.auth.AuthController;
import doan.cuoiky.nhom1.dtos.request.auth.RegisterRequestDTO;
import doan.cuoiky.nhom1.shared.annotation.RateLimit;
import doan.cuoiky.nhom1.shared.exception.GlobalExceptionHandling;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.time.Clock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class RateLimitAspectTest {
  private final RateLimitProperties properties = new RateLimitProperties();
  private MockMvc mvc;

  @BeforeEach
  void setUp() {
    AspectJProxyFactory factory = new AspectJProxyFactory(new SampleController());
    factory.setProxyTargetClass(true);
    factory.addAspect(
        new RateLimitAspect(
            new RateLimitService(Clock.systemUTC()), new ClientIpResolver(properties)));
    mvc =
        MockMvcBuilders.standaloneSetup((Object) factory.getProxy())
            .setControllerAdvice(new GlobalExceptionHandling())
            .build();
  }

  @Test
  void returns429PerIp() throws Exception {
    call("/limited", "a", "10.0.0.1").andExpect(status().isOk());
    call("/limited", "a", "10.0.0.1").andExpect(status().isOk());
    call("/limited", "a", "10.0.0.1")
        .andExpect(status().isTooManyRequests())
        .andExpect(header().exists("Retry-After"))
        .andExpect(jsonPath("$.errorCode").value("COMMON.007"));
    call("/limited", "a", "10.0.0.2").andExpect(status().isOk());
  }

  @Test
  void invalidInputDoesNotUseAnAttempt() throws Exception {
    for (int i = 0; i < 5; i++) {
      call("/limited", "", "10.0.0.1").andExpect(status().isBadRequest());
    }
    call("/limited", "a", "10.0.0.1").andExpect(status().isOk());
  }

  @Test
  void doesNotLimitWithoutCapacityOrClientIp() throws Exception {
    for (int i = 0; i < 5; i++) {
      call("/unlimited", "a", "10.0.0.1").andExpect(status().isOk());
    }
    properties.setClientIpHeader("CF-Connecting-IP");
    for (int i = 0; i < 5; i++) {
      call("/limited", "a", "10.0.0.1").andExpect(status().isOk());
    }
  }

  @Test
  void registerAllowsFiveCallsPerHour() throws Exception {
    RateLimit limit =
        AuthController.class
            .getMethod("register", RegisterRequestDTO.class)
            .getAnnotation(RateLimit.class);
    assertThat(limit.capacity()).isEqualTo(5);
    assertThat(limit.windowSeconds()).isEqualTo(3600);
  }

  private ResultActions call(String path, String name, String ip) throws Exception {
    return mvc.perform(
        post(path)
            .contentType(MediaType.APPLICATION_JSON)
            .content("{\"name\":\"" + name + "\"}")
            .with(
                request -> {
                  request.setRemoteAddr(ip);
                  return request;
                }));
  }

  record Body(@NotBlank String name) {}

  @RestController
  static class SampleController {
    @RateLimit(capacity = 2, windowSeconds = 3600)
    @PostMapping("/limited")
    public String limited(@Valid @RequestBody Body body) {
      return "ok";
    }

    @RateLimit
    @PostMapping("/unlimited")
    public String unlimited(@Valid @RequestBody Body body) {
      return "ok";
    }
  }
}
