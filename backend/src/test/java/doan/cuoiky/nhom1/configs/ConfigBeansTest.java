package doan.cuoiky.nhom1.configs;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import doan.cuoiky.nhom1.configs.properties.CloudinaryProperties;
import doan.cuoiky.nhom1.configs.properties.MinioProperties;
import doan.cuoiky.nhom1.configs.properties.PayPalProperties;
import doan.cuoiky.nhom1.configs.swagger.ApiOrderCustomizer;
import io.swagger.v3.oas.models.OpenAPI;
import java.time.LocalDate;
import java.util.TimeZone;
import org.junit.jupiter.api.Test;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;

class ConfigBeansTest {

  @Test
  void dateTimeUsesVietnamTimeZone() {
    TimeZone original = TimeZone.getDefault();
    try {
      DateTimeConfig config = new DateTimeConfig();
      config.init();
      assertThat(TimeZone.getDefault().getID()).isEqualTo("Asia/Ho_Chi_Minh");
      assertThat(config.conversionService().convert("31.12.2026", LocalDate.class))
          .isEqualTo(LocalDate.of(2026, 12, 31));
    } finally {
      TimeZone.setDefault(original);
    }
  }

  @Test
  void openApiUsesJwt() {
    OpenAPI api = new OpenApiConfig().bookstoreOpenAPI();
    assertThat(api.getComponents().getSecuritySchemes().get("Bearer Authentication").getScheme())
        .isEqualTo("bearer");
    assertThat(new OpenApiConfig().groupedOpenApi(mock(ApiOrderCustomizer.class)).getGroup())
        .isEqualTo("api-service");
  }

  @Test
  void paypalContextUsesProperties() throws Exception {
    PayPalProperties properties = new PayPalProperties();
    properties.setClientId("id");
    properties.setClientSecret("secret");
    properties.setMode("sandbox");
    PayPalConfig config = new PayPalConfig(properties);
    assertThat(config.apiContext().getConfigurationMap()).containsEntry("mode", "sandbox");
    assertThat(config.apiContext().getClientID()).isEqualTo("id");
    assertThat(config.oAuthTokenCredential()).isNotNull();
  }

  @Test
  void cloudinaryAndMinio() {
    CloudinaryProperties cloudinary = new CloudinaryProperties();
    cloudinary.setCloudName("cloud");
    assertThat(new CloudinaryConfig(cloudinary).cloudinary().config.cloudName).isEqualTo("cloud");
    MinioProperties minio = new MinioProperties();
    minio.setUrl("http://minio.test:9000");
    minio.setAccessKey("a");
    minio.setSecretKey("b");
    minio.setRegion("us-east-1");
    assertThat(new MinioConfig(minio).minioClient()).isNotNull();
  }

  @Test
  void httpClientsAndScheduler() {
    assertThat(new HttpClientConfig().okHttpClient().readTimeoutMillis()).isEqualTo(30_000);
    assertThat(new RestTemplateConfig().restTemplate()).isNotNull();
    assertThat(new WebClientConfig().webClient()).isNotNull();
    assertThat(new SchedulerConfig().taskScheduler().getThreadNamePrefix())
        .isEqualTo("vexeviet-scheduled-task-");
  }

  @Test
  void webSocketEndpoints() {
    MessageBrokerRegistry broker = mock(MessageBrokerRegistry.class);
    StompEndpointRegistry endpoints = mock(StompEndpointRegistry.class, RETURNS_DEEP_STUBS);
    WebSocketConfig config = new WebSocketConfig();
    config.configureMessageBroker(broker);
    config.registerStompEndpoints(endpoints);
    verify(broker).enableSimpleBroker("/topic");
    verify(broker).setApplicationDestinationPrefixes("/app");
    verify(endpoints).addEndpoint("/ws");
  }
}
