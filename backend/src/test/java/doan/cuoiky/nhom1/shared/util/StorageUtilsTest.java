package doan.cuoiky.nhom1.shared.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import doan.cuoiky.nhom1.shared.enums.common.StorageDomain;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class StorageUtilsTest {

  @ParameterizedTest
  @CsvSource({"anh.png,\\.png", "a.b.jpg,\\.jpg", "khongduoi,''", ".hidden,''", "cham.,''"})
  void objectNameKeepsDomainAndExtension(String filename, String extension) {
    assertThat(StorageUtils.generateObjectName(StorageDomain.USER, filename))
        .matches("users/[0-9a-f-]{36}" + extension);
  }

  @ParameterizedTest
  @ValueSource(strings = {"http://minio:9000", "http://minio:9000/"})
  void publicUrlHasExactlyOneSlash(String endpoint) {
    assertThat(StorageUtils.generatePublicUrl(endpoint, "bucket", "users/a.png"))
        .isEqualTo("http://minio:9000/bucket/users/a.png");
  }

  @Test
  void extractsObjectNameFromUrl() {
    assertThat(StorageUtils.extractObjectName("http://minio:9000/bucket/users/a.png", "bucket"))
        .isEqualTo("users/a.png");
    assertThatThrownBy(() -> StorageUtils.extractObjectName("http://minio/other/a.png", "bucket"))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
