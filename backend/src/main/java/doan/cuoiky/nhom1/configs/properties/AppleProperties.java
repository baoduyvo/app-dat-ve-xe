package doan.cuoiky.nhom1.configs.properties;

import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.apple")
@Getter
@Setter
public class AppleProperties {
  /** Bundle ID của app iOS (thêm Services ID nếu có web). Để trống thì tắt đăng nhập Apple. */
  private List<String> clientIds = List.of();

  private String jwkSetUri = "https://appleid.apple.com/auth/keys";
}
