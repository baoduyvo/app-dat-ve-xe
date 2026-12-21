package doan.cuoiky.nhom1.services.common.storage;

import doan.cuoiky.nhom1.configs.properties.MinioProperties;
import doan.cuoiky.nhom1.shared.util.StorageUtils;
import io.minio.*;
import io.minio.http.Method;
import java.io.IOException;
import java.io.InputStream;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioServiceImpl implements MinioService {

  private final MinioClient minioClient;
  private final MinioProperties minioProperties;

  private static final long MAX_SIZE = 5 * 1024 * 1024;

  @Override
  public String uploadFile(
      String bucketName, String objectName, InputStream stream, String contentType)
      throws Exception {

    ensureBucketExists(bucketName);

    minioClient.putObject(
        PutObjectArgs.builder().bucket(bucketName).object(objectName).stream(
                stream, -1, 10 * 1024 * 1024)
            .contentType(contentType)
            .build());

    return StorageUtils.generatePublicUrl(minioProperties.getUrl(), bucketName, objectName);
  }

  @Override
  public void deleteFile(String bucketName, String objectName) throws Exception {
    minioClient.removeObject(
        RemoveObjectArgs.builder().bucket(bucketName).object(objectName).build());
  }

  @Override
  public String generatePresignedUrl(String bucketName, String objectName, int expiryInSeconds) {
    try {
      return minioClient.getPresignedObjectUrl(
          GetPresignedObjectUrlArgs.builder()
              .method(Method.GET)
              .bucket(bucketName)
              .object(objectName)
              .expiry(expiryInSeconds)
              .build());
    } catch (Exception e) {
      throw new RuntimeException("Error generating presigned URL for object: " + objectName, e);
    }
  }

  @Override
  public String generatePublicUrl(String bucketName, String objectName) {
    return StorageUtils.generatePublicUrl(minioProperties.getUrl(), bucketName, objectName);
  }

  @Override
  public InputStream getFile(String bucketName, String objectName) {
    try {
      return minioClient.getObject(
          GetObjectArgs.builder().bucket(bucketName).object(objectName).build());
    } catch (Exception e) {
      log.error("Error getting file from MinIO: {}/{}", bucketName, objectName, e);
      throw new RuntimeException("Failed to get file from MinIO", e);
    }
  }

  @Override
  public byte[] getFileBytes(String bucketName, String objectName) {
    try (InputStream inputStream = getFile(bucketName, objectName)) {
      return inputStream.readAllBytes();
    } catch (IOException e) {
      throw new RuntimeException("Failed to read file bytes", e);
    }
  }

  private void ensureBucketExists(String bucketName) throws Exception {
    boolean exists =
        minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());

    if (!exists) {
      minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
    }
  }
}
