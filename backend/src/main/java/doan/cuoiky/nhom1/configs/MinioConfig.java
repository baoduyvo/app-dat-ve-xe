package doan.cuoiky.nhom1.configs;

import doan.cuoiky.nhom1.configs.properties.MinioProperties;
import io.minio.MinioClient;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
@Setter
@RequiredArgsConstructor
public class MinioConfig {

  private final MinioProperties minioProperties;

  @Bean
  public MinioClient minioClient() {
    return MinioClient.builder()
        .endpoint(minioProperties.getUrl())
        .credentials(minioProperties.getAccessKey(), minioProperties.getSecretKey())
        .region(minioProperties.getRegion())
        .build();
  }
}
