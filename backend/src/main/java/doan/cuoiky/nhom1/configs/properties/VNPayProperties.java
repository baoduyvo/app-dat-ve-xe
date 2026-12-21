package doan.cuoiky.nhom1.configs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "vn-pay")
public class VNPayProperties {

  private String tmnCode;
  private String hashSecret;
  private String paymentUrl;
  private String callbackUrl;
  private String returnUrl;
  private String apiUrl;
}
