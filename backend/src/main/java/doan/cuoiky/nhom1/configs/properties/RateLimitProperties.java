package doan.cuoiky.nhom1.configs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.rate-limit")
@Getter
@Setter
public class RateLimitProperties {
  /**
   * Header chứa IP thật, do proxy đứng trước ghi đè nên khách không giả được. Để trống khi không có
   * proxy: dùng IP của kết nối.
   */
  private String clientIpHeader;
}
