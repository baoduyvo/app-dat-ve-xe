package doan.cuoiky.nhom1.configs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.server")
@Getter
@Setter
public class AppProperties {
  private String email;
  private String path;
}
