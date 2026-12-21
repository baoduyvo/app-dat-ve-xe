package doan.cuoiky.nhom1.services.common.captcha;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import doan.cuoiky.nhom1.configs.properties.CaptchaProperties;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import okhttp3.OkHttpClient;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TurnstileCaptchaServiceTest {
  private final CaptchaProperties properties = new CaptchaProperties();
  private final CaptchaService service =
      new TurnstileCaptchaService(properties, new OkHttpClient(), new ObjectMapper());
  private HttpServer server;
  private String response = "{\"success\":true}";
  private String received;

  @BeforeEach
  void startServer() throws Exception {
    server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
    server.createContext(
        "/verify",
        exchange -> {
          received = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
          byte[] body = response.getBytes(StandardCharsets.UTF_8);
          exchange.sendResponseHeaders(200, body.length);
          exchange.getResponseBody().write(body);
          exchange.close();
        });
    server.start();
    properties.setSecretKey("khoa");
    properties.setVerifyUrl("http://localhost:" + server.getAddress().getPort() + "/verify");
  }

  @AfterEach
  void stopServer() {
    server.stop(0);
  }

  @Test
  void isDisabledWithoutSecretKey() {
    assertThat(service.isEnabled()).isTrue();
    properties.setSecretKey(" ");
    assertThat(service.isEnabled()).isFalse();
  }

  @Test
  void acceptsTokenConfirmedByProvider() {
    assertThatCode(() -> service.verify("tok")).doesNotThrowAnyException();
    assertThat(received).isEqualTo("secret=khoa&response=tok");
  }

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      value = {
        "{\"success\":false,\"error-codes\":[\"invalid-input-response\"]}|CAPTCHA_INVALID",
        "{\"success\":false,\"error-codes\":[\"timeout-or-duplicate\"]}|CAPTCHA_INVALID",
        "{\"success\":false}|CAPTCHA_INVALID",
        "{\"success\":false,\"error-codes\":[\"invalid-input-secret\"]}|CAPTCHA_UNAVAILABLE",
        "{}|CAPTCHA_UNAVAILABLE",
        "<html>|CAPTCHA_UNAVAILABLE"
      })
  void rejectsEverythingElse(String body, AuthErrorCode expected) {
    response = body;
    assertBusinessError(expected.get(), () -> service.verify("tok"));
  }

  @Test
  void providerDown() {
    server.stop(0);
    assertBusinessError(AuthErrorCode.CAPTCHA_UNAVAILABLE.get(), () -> service.verify("tok"));
  }
}
