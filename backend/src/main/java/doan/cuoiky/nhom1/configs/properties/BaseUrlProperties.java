package doan.cuoiky.nhom1.configs.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "spring.base-url")
@Getter
@Setter
public class BaseUrlProperties {
  private String backend = "https://vexeviet-product-api.onrender.com";
  private String frontend = "https://vexeviet-product-api.onrender.com";
}
