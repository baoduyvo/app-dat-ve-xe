package doan.cuoiky.nhom1.services.common.storage;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.cloudinary.Cloudinary;
import com.cloudinary.Uploader;
import doan.cuoiky.nhom1.shared.error.common.StorageErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.mock.web.MockMultipartFile;

class CloudinaryServiceTest extends MockitoTestBase {
  @Mock Cloudinary cloudinary;
  @Mock Uploader uploader;
  @InjectMocks CloudinaryService service;

  @BeforeEach
  void setUp() {
    lenient().when(cloudinary.uploader()).thenReturn(uploader);
  }

  @Test
  void uploadAvatarOverwritesPerUser() throws Exception {
    var params = uploadReturnsUrl();
    assertThat(service.uploadAvatar(file("image/png", 10), 7L)).isEqualTo("https://anh.png");
    assertThat(params.getValue())
        .containsEntry("folder", "vexeviet/avatars")
        .containsEntry("public_id", "avatar_7")
        .containsEntry("overwrite", true)
        .containsKey("transformation");
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"application/pdf", "image/gif"})
  void avatarMustBeAllowedImage(String contentType) {
    assertBusinessError(
        StorageErrorCode.INVALID_IMAGE_TYPE.get(),
        () -> service.uploadAvatar(file(contentType, 10), 7L));
  }

  @Test
  void fileMustNotBeEmptyOrTooLarge() {
    assertBusinessError(
        StorageErrorCode.INVALID_FILE.get(), () -> service.uploadFile(file("image/png", 0), "x"));
    assertBusinessError(StorageErrorCode.INVALID_FILE.get(), () -> service.uploadFile(null, "x"));
    assertBusinessError(
        StorageErrorCode.FILE_TOO_LARGE.get(),
        () -> service.uploadFile(file("image/png", 5 * 1024 * 1024 + 1), "x"));
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = " ")
  void otherFilesGetRandomId(String publicId) throws Exception {
    var params = uploadReturnsUrl();
    service.uploadFile(file(null, 10), "docs", publicId);
    assertThat(params.getValue()).doesNotContainKeys("overwrite", "transformation");
    assertThat((String) params.getValue().get("public_id")).hasSize(36);
  }

  @ParameterizedTest
  @CsvSource(
      value = {"image/png,png", "application/pdf,NULL", "NULL,NULL"},
      nullValues = "NULL")
  void uploadStreamSetsImageFormat(String mimeType, String format) throws Exception {
    var params = uploadReturnsUrl();
    service.uploadFile("tickets", "t1", new ByteArrayInputStream(new byte[] {1}), mimeType);
    assertThat(params.getValue().get("format")).isEqualTo(format);
    assertThat(params.getValue()).containsEntry("folder", "vexeviet/tickets");
  }

  @Test
  void uploadErrors() throws Exception {
    when(uploader.upload(any(), any())).thenThrow(new IOException("loi"));
    assertBusinessError(
        StorageErrorCode.UPLOAD_FAILED.get(), () -> service.uploadFile(file("a/b", 1), "x"));
    assertBusinessError(
        StorageErrorCode.UPLOAD_FAILED.get(),
        () -> service.uploadFile("x", "y", new ByteArrayInputStream(new byte[1]), null));
  }

  @ParameterizedTest
  @ValueSource(strings = {"ok", "not found", "error"})
  void deleteFile(String result) throws Exception {
    when(uploader.destroy(eq("a"), any())).thenReturn(Map.of("result", result));
    assertThatCode(() -> service.deleteFile("a")).doesNotThrowAnyException();
  }

  @Test
  void deleteError() throws Exception {
    when(uploader.destroy(eq("a"), any())).thenThrow(new IOException("loi"));
    assertBusinessError(StorageErrorCode.DELETE_FAILED.get(), () -> service.deleteFile("a"));
  }

  @Test
  void deleteByUrlExtractsPublicId() throws Exception {
    when(uploader.destroy(any(), any())).thenThrow(new IOException("loi"));
    service.deleteFileByUrl("https://res.test/image/upload/v123/vexeviet/avatars/avatar_7.png");
    verify(uploader).destroy(eq("vexeviet/avatars/avatar_7"), any());
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {" ", "default.png", "https://x/upload/khongduoi"})
  void deleteByUrlIgnoresOtherUrls(String url) {
    service.deleteFileByUrl(url);
    verifyNoInteractions(uploader);
  }

  private ArgumentCaptor<Map<String, Object>> uploadReturnsUrl() throws IOException {
    ArgumentCaptor<Map<String, Object>> params = ArgumentCaptor.captor();
    when(uploader.upload(any(), params.capture()))
        .thenReturn(Map.of("secure_url", "https://anh.png"));
    return params;
  }

  private static MockMultipartFile file(String contentType, int size) {
    return new MockMultipartFile("file", "a", contentType, new byte[size]);
  }
}
