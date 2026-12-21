package doan.cuoiky.nhom1.shared.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.Test;

class EmailUtilsTest {

  @Test
  void ignoresCaseAndSurroundingSpaces() {
    assertThat(EmailUtils.normalize("  A@X.com ")).isEqualTo("a@x.com");
    assertThat(EmailUtils.normalize("a@x.com")).isEqualTo("a@x.com");
    assertThat(EmailUtils.normalize(null)).isNull();
  }

  @Test
  void doesNotDependOnServerLanguage() {
    Locale old = Locale.getDefault();
    try {
      Locale.setDefault(Locale.forLanguageTag("tr"));
      assertThat(EmailUtils.normalize("INFO@X.COM")).isEqualTo("info@x.com");
    } finally {
      Locale.setDefault(old);
    }
  }
}
