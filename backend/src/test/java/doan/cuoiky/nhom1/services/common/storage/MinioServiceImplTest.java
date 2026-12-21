package doan.cuoiky.nhom1.services.common.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.configs.properties.MinioProperties;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import io.minio.GetObjectResponse;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;

class MinioServiceImplTest extends MockitoTestBase {
  @Mock MinioClient client;
  private MinioServiceImpl service;

  @BeforeEach
  void setUp() {
    MinioProperties properties = new MinioProperties();
    properties.setUrl("http://minio.test");
    service = new MinioServiceImpl(client, properties);
  }

  @ParameterizedTest
  @ValueSource(booleans = {true, false})
  void uploadCreatesBucketWhenMissing(boolean exists) throws Exception {
    when(client.bucketExists(any())).thenReturn(exists);
    String url =
        service.uploadFile("bucket", "a.png", new ByteArrayInputStream(new byte[1]), "image/png");
    assertThat(url).isEqualTo("http://minio.test/bucket/a.png");
    assertThat(service.generatePublicUrl("bucket", "a.png")).isEqualTo(url);
    verify(client, times(exists ? 0 : 1)).makeBucket(any(MakeBucketArgs.class));
    verify(client).putObject(any(PutObjectArgs.class));
  }

  @Test
  void delete() throws Exception {
    service.deleteFile("bucket", "a.png");
    verify(client).removeObject(any(RemoveObjectArgs.class));
  }

  @Test
  void presignedUrl() throws Exception {
    when(client.getPresignedObjectUrl(any()))
        .thenReturn("http://ky")
        .thenThrow(new IllegalStateException());
    assertThat(service.generatePresignedUrl("bucket", "a.png", 60)).isEqualTo("http://ky");
    assertThatThrownBy(() -> service.generatePresignedUrl("bucket", "a.png", 60))
        .hasMessageContaining("a.png");
  }

  @Test
  void readFile() throws Exception {
    GetObjectResponse object = mock(GetObjectResponse.class);
    when(object.readAllBytes()).thenReturn(new byte[] {1, 2}).thenThrow(new IOException());
    when(client.getObject(any())).thenReturn(object, object).thenThrow(new IllegalStateException());
    assertThat(service.getFileBytes("bucket", "a.png")).containsExactly(1, 2);
    assertThatThrownBy(() -> service.getFileBytes("bucket", "a.png"))
        .hasMessage("Failed to read file bytes");
    assertThatThrownBy(() -> service.getFile("bucket", "a.png"))
        .hasMessage("Failed to get file from MinIO");
  }
}
