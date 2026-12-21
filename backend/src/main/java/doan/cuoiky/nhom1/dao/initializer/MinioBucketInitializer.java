package doan.cuoiky.nhom1.dao.initializer;

import doan.cuoiky.nhom1.configs.properties.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.SetBucketPolicyArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile("!prod")
@Slf4j
@Component
@RequiredArgsConstructor
public class MinioBucketInitializer implements CommandLineRunner {
  private final MinioClient minioClient;
  private final MinioProperties minioProperties;

  @Override
  public void run(String... args) throws Exception {
    try {
      boolean exists =
          minioClient.bucketExists(
              BucketExistsArgs.builder().bucket(minioProperties.getBucketName()).build());
      if (!exists) {
        minioClient.makeBucket(
            MakeBucketArgs.builder().bucket(minioProperties.getBucketName()).build());
        setBucketPublic(minioProperties.getBucketName());
        log.info("✅ MinIO bucket '{}' created successfully", minioProperties.getBucketName());
      } else {
        log.info("ℹ️ MinIO bucket '{}' already exists", minioProperties.getBucketName());
      }
    } catch (Exception e) {
      log.error("❌ Failed to initialize MinIO bucket", e);
      throw new RuntimeException("MinIO bucket initialization failed", e);
    }
  }

  private void setBucketPublic(String bucketName) throws Exception {

    String policy =
        """
        {
          "Version": "2012-10-17",
          "Statement": [
            {
              "Effect": "Allow",
              "Principal": "*",
              "Action": ["s3:GetObject"],
              "Resource": ["arn:aws:s3:::%s/*"]
            }
          ]
        }
        """
            .formatted(bucketName);

    minioClient.setBucketPolicy(
        SetBucketPolicyArgs.builder().bucket(bucketName).config(policy).build());

    log.info("🌍 MinIO bucket '{}' is now PUBLIC-READ", bucketName);
  }
}
