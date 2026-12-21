package doan.cuoiky.nhom1.services.auth;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import doan.cuoiky.nhom1.configs.properties.GoogleProperties;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedConstruction;

/** Không gọi Google thật: HTTP client và bộ kiểm tra chữ ký đều được giả lập. */
class GoogleAuthServiceTest extends MockitoTestBase {
  private static final String TOKEN_JSON =
      "{\"access_token\":\"acc\",\"refresh_token\":\"ref\",\"expires_in\":3600,\"id_token\":\"idt\"}";

  @Mock OkHttpClient httpClient;
  @Mock Call call;
  @Mock GoogleIdTokenVerifier verifier;
  @Mock GoogleIdToken idToken;
  private final GoogleIdToken.Payload payload = new GoogleIdToken.Payload();
  private GoogleAuthService service;

  @BeforeEach
  void setUp() {
    GoogleProperties properties = new GoogleProperties();
    properties.setClientId("client");
    properties.setClientSecret("secret");
    properties.setRedirectUri("http://app.test/callback");
    service = new GoogleAuthService(properties, httpClient);
    payload.setSubject("G1");
    payload.setEmail("a@test.vn").setEmailVerified(true);
    payload.set("name", "An").set("picture", "http://anh.png");
    lenient().when(idToken.getPayload()).thenReturn(payload);
    lenient().when(httpClient.newCall(any())).thenReturn(call);
  }

  @Test
  void verifyToken() throws Exception {
    when(verifier.verify("tok")).thenReturn(idToken);
    try (var builders = googleVerifier()) {
      var info = service.verifyToken("tok");
      assertThat(info.getProviderUserId()).isEqualTo("G1");
      assertThat(info.getEmail()).isEqualTo("a@test.vn");
      assertThat(info.getName()).isEqualTo("An");
      assertThat(info.getProvider()).isEqualTo("GOOGLE");
      verify(builders.constructed().get(0)).setAudience(List.of("client"));
    }
  }

  @Test
  void verifyTokenRejectsInvalidOrUnverified() throws Exception {
    try (var builders = googleVerifier()) {
      assertThatThrownBy(() -> service.verifyToken("tok"))
          .hasMessage("Failed to verify Google token");
      when(verifier.verify("tok")).thenReturn(idToken);
      payload.setEmailVerified(false);
      assertThatThrownBy(() -> service.verifyToken("tok"))
          .hasRootCauseMessage("Email not verified");
      payload.setEmailVerified(null);
      assertThatThrownBy(() -> service.verifyToken("tok"))
          .hasRootCauseMessage("Email not verified");
    }
  }

  @Test
  void exchangesCodeForTokens() throws Exception {
    respond(200, TOKEN_JSON);
    when(verifier.verify("idt")).thenReturn(idToken);
    try (var builders = googleVerifier()) {
      var info = service.verifyAuthorizationCode("code");
      assertThat(info.getEmail()).isEqualTo("a@test.vn");
      assertThat(info.getAccessToken()).isEqualTo("acc");
      assertThat(info.getRefreshToken()).isEqualTo("ref");
      assertThat(info.getExpiresAt()).isAfter(Instant.now().plusSeconds(3000));
    }
  }

  @Test
  void expiryIsOptional() throws Exception {
    respond(200, "{\"id_token\":\"idt\"}");
    when(verifier.verify("idt")).thenReturn(idToken);
    try (var builders = googleVerifier()) {
      assertThat(service.verifyAuthorizationCode("code").getExpiresAt()).isNull();
    }
  }

  @Test
  void codeWithInvalidIdTokenOrUnverifiedEmail() throws Exception {
    try (var builders = googleVerifier()) {
      respond(200, TOKEN_JSON);
      assertRejected(AuthErrorCode.AUTH_INVALID_TOKEN);
      when(verifier.verify("idt")).thenReturn(idToken);
      payload.setEmailVerified(false);
      respond(200, TOKEN_JSON);
      assertRejected(AuthErrorCode.AUTH_PROVIDER_EMAIL_NOT_VERIFIED);
      payload.setEmailVerified(null);
      respond(200, TOKEN_JSON);
      assertRejected(AuthErrorCode.AUTH_PROVIDER_EMAIL_NOT_VERIFIED);
    }
  }

  @Test
  void googleErrorsBecomeConnectionError() throws Exception {
    respond(400, "{}");
    assertRejected(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR);
    when(call.execute()).thenThrow(new IOException("mat mang"));
    assertRejected(AuthErrorCode.AUTH_PROVIDER_CONNECTION_ERROR);
  }

  private void assertRejected(AuthErrorCode expected) {
    assertBusinessError(expected.get(), () -> service.verifyAuthorizationCode("code"));
  }

  private void respond(int code, String body) throws IOException {
    Response response =
        new Response.Builder()
            .request(new Request.Builder().url("http://google.test").build())
            .protocol(Protocol.HTTP_1_1)
            .code(code)
            .message("")
            .body(ResponseBody.create(body, okhttp3.MediaType.get("application/json")))
            .build();
    when(call.execute()).thenReturn(response);
  }

  private MockedConstruction<GoogleIdTokenVerifier.Builder> googleVerifier() {
    return mockConstruction(
        GoogleIdTokenVerifier.Builder.class,
        (builder, context) -> {
          when(builder.setAudience(any())).thenReturn(builder);
          when(builder.build()).thenReturn(verifier);
        });
  }
}
