package doan.cuoiky.nhom1.services.common.captcha;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.configs.properties.CaptchaProperties;
import doan.cuoiky.nhom1.shared.error.auth.AuthErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.io.IOException;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Call;
import okhttp3.FormBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/** Cloudflare Turnstile. Mỗi token chỉ dùng được một lần, do Cloudflare kiểm tra. */
@Service
@Slf4j
@RequiredArgsConstructor
public class TurnstileCaptchaService implements CaptchaService {

  private static final Duration TIMEOUT = Duration.ofSeconds(5);

  private final CaptchaProperties captchaProperties;
  private final OkHttpClient okHttpClient;
  private final ObjectMapper objectMapper;

  @Override
  public boolean isEnabled() {
    return StringUtils.hasText(captchaProperties.getSecretKey());
  }

  @Override
  public void verify(String captchaToken) {
    JsonNode result = callProvider(captchaToken);
    if (result.path("success").asBoolean(false)) {
      return;
    }

    String errors = result.path("error-codes").toString();
    // Khóa bí mật sai là lỗi cấu hình của máy chủ, không phải lỗi của khách
    if (errors.contains("input-secret") || errors.contains("internal-error")) {
      log.error("Captcha provider cannot verify tokens: {}", errors);
      throw new BusinessException(AuthErrorCode.CAPTCHA_UNAVAILABLE.get());
    }
    log.warn("Captcha rejected: {}", errors);
    throw new BusinessException(AuthErrorCode.CAPTCHA_INVALID.get());
  }

  private JsonNode callProvider(String captchaToken) {
    Request request =
        new Request.Builder()
            .url(captchaProperties.getVerifyUrl())
            .post(
                new FormBody.Builder()
                    .add("secret", captchaProperties.getSecretKey())
                    .add("response", captchaToken)
                    .build())
            .build();
    Call call = okHttpClient.newCall(request);
    call.timeout().timeout(TIMEOUT.toMillis(), TimeUnit.MILLISECONDS);

    try (Response response = call.execute()) {
      JsonNode body =
          response.body() == null ? null : objectMapper.readTree(response.body().string());
      if (body == null || !body.has("success")) {
        throw new IOException("Unexpected response, status " + response.code());
      }
      return body;
    } catch (IOException e) {
      log.error("Failed to call captcha provider", e);
      throw new BusinessException(AuthErrorCode.CAPTCHA_UNAVAILABLE.get());
    }
  }
}
