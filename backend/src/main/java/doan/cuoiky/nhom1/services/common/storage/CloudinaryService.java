package doan.cuoiky.nhom1.services.common.storage;

import com.cloudinary.Cloudinary;
import doan.cuoiky.nhom1.shared.error.common.StorageErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
@Slf4j
public class CloudinaryService {

  private final Cloudinary cloudinary;

  private static final String DEFAULT_FOLDER = "vexeviet";
  private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
  private static final String[] ALLOWED_IMAGE_TYPES = {
    "image/jpeg", "image/png", "image/jpg", "image/webp"
  };

  /** Upload avatar with user-specific public ID Automatically overwrites previous avatar */
  public String uploadAvatar(MultipartFile file, Long userId) {
    validateImageFile(file);

    String publicId = "avatar_" + userId;
    String folder = "avatars";

    return uploadFile(file, folder, publicId);
  }

  /** Upload general file with auto-generated public ID */
  public String uploadFile(MultipartFile file, String folder) {
    return uploadFile(file, folder, null);
  }

  /** Upload file with specific public ID */
  public String uploadFile(MultipartFile file, String folder, String publicId) {
    validateFile(file);

    try {
      Map<String, Object> params = new HashMap<>();
      params.put("folder", DEFAULT_FOLDER + "/" + folder);
      params.put("resource_type", "auto");

      if (publicId != null && !publicId.isBlank()) {
        params.put("public_id", publicId);
        params.put("overwrite", true);
        params.put("invalidate", true); // Clear CDN cache
      } else {
        // Auto-generate unique public ID
        params.put("public_id", UUID.randomUUID().toString());
      }

      // Image optimization
      if (isImage(file)) {
        params.put("transformation", "q_auto:good,f_auto");
      }

      @SuppressWarnings("unchecked")
      Map<String, Object> uploadResult = cloudinary.uploader().upload(file.getBytes(), params);

      String url = (String) uploadResult.get("secure_url");
      log.info("✅ Upload file successful: {}", url);
      return url;

    } catch (IOException e) {
      log.error("❌ Upload file failed: {}", e.getMessage(), e);
      throw new BusinessException(StorageErrorCode.UPLOAD_FAILED.get());
    }
  }

  /** Upload from InputStream */
  public String uploadFile(
      String subFolder, String publicId, InputStream inputStream, String mimeType) {
    try {
      Map<String, Object> params = new HashMap<>();
      params.put("folder", DEFAULT_FOLDER + "/" + subFolder);
      params.put("public_id", publicId);
      params.put("overwrite", true);
      params.put("invalidate", true);
      params.put("resource_type", "auto");

      if (mimeType != null && mimeType.startsWith("image/")) {
        String format = mimeType.substring(6); // "image/png" -> "png"
        params.put("format", format);
      }

      @SuppressWarnings("unchecked")
      Map<String, Object> uploadResult =
          cloudinary.uploader().upload(inputStream.readAllBytes(), params);

      String url = (String) uploadResult.get("secure_url");
      log.info("✅ Upload file successful: {}", url);
      return url;

    } catch (IOException e) {
      log.error("❌ Upload file failed: {}", e.getMessage(), e);
      throw new BusinessException(StorageErrorCode.UPLOAD_FAILED.get());
    }
  }

  /** Delete file by public ID */
  public void deleteFile(String publicId) {
    try {
      Map result = cloudinary.uploader().destroy(publicId, Map.of("resource_type", "auto"));
      String res = (String) result.get("result");

      if (!"ok".equals(res) && !"not found".equals(res)) {
        log.warn("⚠️ Cloudinary delete unsuccessful (publicId={}): {}", publicId, res);
      } else {
        log.info("✅ Cloudinary delete successful: {}", publicId);
      }
    } catch (IOException e) {
      log.error("❌ Cloudinary delete failed (publicId={}): {}", publicId, e.getMessage(), e);
      throw new BusinessException(StorageErrorCode.DELETE_FAILED.get());
    }
  }

  /** Delete file by URL */
  public void deleteFileByUrl(String fileUrl) {
    if (fileUrl == null || fileUrl.isBlank()) {
      return;
    }

    try {
      String publicId = extractPublicIdFromUrl(fileUrl);
      if (publicId != null) {
        deleteFile(publicId);
      }
    } catch (Exception e) {
      log.warn("Failed to delete file by URL: {}", fileUrl, e);
    }
  }

  /**
   * Extract public ID from Cloudinary URL Example:
   * https://res.cloudinary.com/demo/image/upload/v1234/vexeviet/avatars/avatar_123.jpg Returns:
   * vexeviet/avatars/avatar_123
   */
  private String extractPublicIdFromUrl(String url) {
    try {
      String[] parts = url.split("/upload/");
      if (parts.length < 2) return null;

      String afterUpload = parts[1];
      // Remove version (v1234567890/)
      String withoutVersion = afterUpload.replaceFirst("v\\d+/", "");
      // Remove file extension
      return withoutVersion.substring(0, withoutVersion.lastIndexOf('.'));
    } catch (Exception e) {
      log.warn("Failed to extract public ID from URL: {}", url);
      return null;
    }
  }

  /** Validate general file */
  private void validateFile(MultipartFile file) {
    if (file == null || file.isEmpty()) {
      throw new BusinessException(StorageErrorCode.INVALID_FILE.get());
    }

    if (file.getSize() > MAX_FILE_SIZE) {
      throw new BusinessException(StorageErrorCode.FILE_TOO_LARGE.get());
    }
  }

  /** Validate image file specifically */
  private void validateImageFile(MultipartFile file) {
    validateFile(file);

    String contentType = file.getContentType();
    if (contentType == null || !isAllowedImageType(contentType)) {
      throw new BusinessException(StorageErrorCode.INVALID_IMAGE_TYPE.get());
    }
  }

  /** Check if file is an image */
  private boolean isImage(MultipartFile file) {
    String contentType = file.getContentType();
    return contentType != null && contentType.startsWith("image/");
  }

  /** Check if image type is allowed */
  private boolean isAllowedImageType(String contentType) {
    for (String allowedType : ALLOWED_IMAGE_TYPES) {
      if (allowedType.equals(contentType)) {
        return true;
      }
    }
    return false;
  }
}
