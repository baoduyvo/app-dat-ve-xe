package doan.cuoiky.nhom1.configs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.otp")
@Getter
@Setter
public class OTPProperties {
  private int length = 6;
  private int expiryMinutes = 5;
  private int maxAttempts = 3;
}
