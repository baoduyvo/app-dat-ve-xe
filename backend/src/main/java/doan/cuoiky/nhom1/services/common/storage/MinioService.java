package doan.cuoiky.nhom1.services.common.storage;

import java.io.InputStream;

public interface MinioService {

  String uploadFile(String bucketName, String objectName, InputStream stream, String contentType)
      throws Exception;

  String generatePresignedUrl(String bucketName, String objectName, int expiryInSeconds);

  void deleteFile(String bucketName, String objectName) throws Exception;

  String generatePublicUrl(String bucketName, String objectName);

  InputStream getFile(String bucketName, String objectName);

  byte[] getFileBytes(String bucketName, String objectName);
}
