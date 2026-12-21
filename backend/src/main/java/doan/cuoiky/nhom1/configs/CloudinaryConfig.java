package doan.cuoiky.nhom1.configs;

import com.cloudinary.Cloudinary;
import doan.cuoiky.nhom1.configs.properties.CloudinaryProperties;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class CloudinaryConfig {

  private final CloudinaryProperties cloudinaryProperties;

  @Bean
  public Cloudinary cloudinary() {

    Map<String, String> config = new HashMap<>();
    config.put("cloud_name", cloudinaryProperties.getCloudName());
    config.put("api_key", cloudinaryProperties.getApiKey());
    config.put("api_secret", cloudinaryProperties.getApiSecret());
    return new Cloudinary(config);
  }
}
