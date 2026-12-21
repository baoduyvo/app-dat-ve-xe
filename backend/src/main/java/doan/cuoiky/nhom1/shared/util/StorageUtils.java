package doan.cuoiky.nhom1.shared.util;

import doan.cuoiky.nhom1.shared.enums.common.StorageDomain;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StorageUtils {

  private static final String LOCAL_IMAGE_URL = "http://localhost:9000/vexeviet/";

  public static String generateObjectName(StorageDomain storageDomain, String originalFilename) {
    var key = String.format("%s/%s", storageDomain.getDomainName(), UUID.randomUUID());

    String extension = "";

    int dotIndex = originalFilename.lastIndexOf('.');
    if (dotIndex > 0 && dotIndex < originalFilename.length() - 1) {
      extension = originalFilename.substring(dotIndex);
    }

    return key + extension;
  }

  public static String generatePublicUrl(String endpoint, String bucketName, String objectName) {
    String cleanEndpoint =
        endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;

    return cleanEndpoint + "/" + bucketName + "/" + objectName;
  }

  /** Ảnh cũ chỉ lưu tên file trên MinIO; ảnh trên Cloudinary đã là URL đầy đủ thì giữ nguyên */
  public static String toImageUrl(String value) {
    if (value == null || value.startsWith("http://") || value.startsWith("https://")) {
      return value;
    }
    return LOCAL_IMAGE_URL + value;
  }

  public static String extractObjectName(String fileUrl, String bucketName) {
    int index = fileUrl.indexOf(bucketName + "/");
    if (index == -1) {
      throw new IllegalArgumentException("Invalid MinIO file URL");
    }
    return fileUrl.substring(index + bucketName.length() + 1);
  }
}
