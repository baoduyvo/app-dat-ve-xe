package doan.cuoiky.nhom1.configs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.captcha")
@Getter
@Setter
public class CaptchaProperties {
  /** Để trống thì tắt CAPTCHA. */
  private String secretKey;

  private String verifyUrl = "https://challenges.cloudflare.com/turnstile/v0/siteverify";

  /** Số lần đăng ký không cần CAPTCHA của mỗi IP trong một giờ. */
  private int freePerIp = 2;

  /** Số lần đăng ký không cần CAPTCHA của cả hệ thống trong 10 phút. */
  private int freeInTotal = 30;
}
