package doan.cuoiky.nhom1.services.common.email;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.configs.properties.BaseUrlProperties;
import doan.cuoiky.nhom1.configs.properties.EmailProperties;
import doan.cuoiky.nhom1.configs.properties.ResendProperties;
import doan.cuoiky.nhom1.shared.error.common.EmailErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.IContext;
import reactor.core.publisher.Mono;

class ResendClientServiceTest extends MockitoTestBase {
  @Mock TemplateEngine templateEngine;
  private final List<ClientRequest> requests = new ArrayList<>();
  private HttpStatus responseStatus = HttpStatus.OK;
  private ResendClientService service;

  @BeforeEach
  void setUp() {
    WebClient webClient =
        WebClient.builder()
            .baseUrl("http://resend.test")
            .exchangeFunction(
                request -> {
                  requests.add(request);
                  return Mono.just(ClientResponse.create(responseStatus).body("{}").build());
                })
            .build();
    ResendProperties resend = new ResendProperties();
    resend.setApiKey("khoa");
    EmailProperties email = new EmailProperties();
    BaseUrlProperties urls = new BaseUrlProperties();
    urls.setFrontend("http://app.test");
    service = new ResendClientService(webClient, resend, email, urls, templateEngine);
  }

  static Stream<Arguments> emails() {
    return EmailCases.all();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("emails")
  void sendsEachEmail(
      String template, Consumer<EmailService> send, String subject, String key, Object value) {
    ArgumentCaptor<IContext> context = ArgumentCaptor.forClass(IContext.class);
    when(templateEngine.process(eq(template), context.capture())).thenReturn("<p>x</p>");
    send.accept(service);
    assertThat(requests).hasSize(1);
    assertThat(requests.get(0).url()).hasToString("http://resend.test/emails");
    assertThat(requests.get(0).headers().getFirst("Authorization")).isEqualTo("Bearer khoa");
    assertThat(context.getValue().getVariable(key)).isEqualTo(value);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("emails")
  void failureBecomesBusinessError(
      String template, Consumer<EmailService> send, String subject, String key, Object value) {
    responseStatus = HttpStatus.INTERNAL_SERVER_ERROR;
    when(templateEngine.process(eq(template), any(IContext.class))).thenReturn("x");
    assertBusinessError(EmailErrorCode.EMAIL_SEND_FAILED.get(), () -> send.accept(service));
  }
}
