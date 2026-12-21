package doan.cuoiky.nhom1.configs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import doan.cuoiky.nhom1.configs.filter.AuthenticationFilter;
import doan.cuoiky.nhom1.configs.properties.InternalApiProperties;
import doan.cuoiky.nhom1.controllers.admin.HomeAdminController;
import doan.cuoiky.nhom1.controllers.auth.AuthController;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.facade.auth.AuthFacade;
import doan.cuoiky.nhom1.facade.home.DashboardFacade;
import doan.cuoiky.nhom1.services.auth.OAuthStateService;
import doan.cuoiky.nhom1.services.common.jwt.JwtService;
import doan.cuoiky.nhom1.shared.exception.GlobalExceptionHandling;
import doan.cuoiky.nhom1.shared.security.SecurityProblemSupport;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/** Phân quyền thật của SecurityConfig, không cần database. */
@SpringJUnitWebConfig(SecurityConfigTest.Config.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class SecurityConfigTest {
  private final WebApplicationContext context;
  private MockMvc mvc;

  SecurityConfigTest(WebApplicationContext context) {
    this.context = context;
  }

  @BeforeEach
  void setUp() {
    mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
  }

  @Test
  void loginIsPublic() throws Exception {
    mvc.perform(
            post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"a@test.vn\",\"password\":\"matkhau123\"}"))
        .andExpect(status().isOk());
  }

  @ParameterizedTest
  @ValueSource(strings = {"/api/v1/admin/dashboard", "/api/v1/promotions/active"})
  void otherApisNeedLogin(String path) throws Exception {
    mvc.perform(get(path))
        .andExpect(status().isUnauthorized())
        .andExpect(jsonPath("$.code").value(401));
  }

  @Test
  void adminCanOpenAdminApi() throws Exception {
    mvc.perform(get("/api/v1/admin/dashboard").with(user("admin").roles("ADMIN")))
        .andExpect(status().isOk());
  }

  @Test
  void clientCannotOpenAdminApi() throws Exception {
    mvc.perform(get("/api/v1/admin/dashboard").with(user("client").roles("CLIENT")))
        .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(200));
    verify(context.getBean(DashboardFacade.class), never()).getAdminDashboardOverview();
  }

  @Test
  void missingRoleReturns403() throws Exception {
    mvc.perform(get("/api/v1/admin/dashboard").with(user("client").roles("CLIENT")))
        .andExpect(status().isForbidden());
  }

  @Test
  void googleLoginRedirectIsPublic() throws Exception {
    mvc.perform(get("/api/v1/auth/google/google/redirect"))
        .andExpect(result -> assertThat(result.getResponse().getStatus()).isNotEqualTo(401));
  }

  @Test
  void corsAllowsOnlyKnownOrigins() throws Exception {
    mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options(
                    "/api/v1/auth/login")
                .header("Origin", "http://localhost:3000")
                .header("Access-Control-Request-Method", "POST"))
        .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));
    mvc.perform(
            org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options(
                    "/api/v1/auth/login")
                .header("Origin", "http://xau.test")
                .header("Access-Control-Request-Method", "POST"))
        .andExpect(status().isForbidden());
  }

  @Test
  void passwordsAreHashedWithBcrypt() {
    PasswordEncoder encoder = context.getBean(PasswordEncoder.class);
    String hash = encoder.encode("matkhau123");
    assertThat(hash).startsWith("$2a$");
    assertThat(encoder.matches("matkhau123", hash)).isTrue();
    assertThat(context.getBean(AuthenticationManager.class)).isNotNull();
  }

  @Configuration
  @EnableWebMvc
  @Import({
    SecurityConfig.class,
    CorsConfig.class,
    SecurityProblemSupport.class,
    AuthenticationFilter.class,
    GlobalExceptionHandling.class
  })
  static class Config {
    @Bean
    JwtService jwtService() {
      return mock(JwtService.class);
    }

    @Bean
    UserRepository userRepository() {
      return mock(UserRepository.class);
    }

    @Bean
    InternalApiProperties internalApiProperties() {
      return new InternalApiProperties();
    }

    @Bean
    DashboardFacade dashboardFacade() {
      DashboardFacade facade = mock(DashboardFacade.class);
      when(facade.getAdminDashboardOverview()).thenReturn(BaseResponse.success());
      return facade;
    }

    @Bean
    HomeAdminController homeAdminController(DashboardFacade dashboardFacade) {
      return new HomeAdminController(null, null, null, dashboardFacade);
    }

    @Bean
    AuthController authController() {
      return new AuthController(
          mock(AuthFacade.class), null, null, new OAuthStateService(), null, null, Map.of());
    }
  }
}
