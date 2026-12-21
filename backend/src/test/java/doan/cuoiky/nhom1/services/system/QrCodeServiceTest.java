package doan.cuoiky.nhom1.services.system;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import java.io.ByteArrayInputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class QrCodeServiceTest {
  private final QrCodeService service = new QrCodeService();

  @Test
  void generatedImageCanBeScannedBack() throws Exception {
    byte[] png = service.generatePng("ticketCode=abc|seat=A1");
    var bitmap =
        new com.google.zxing.BinaryBitmap(
            new com.google.zxing.common.HybridBinarizer(
                new BufferedImageLuminanceSource(ImageIO.read(new ByteArrayInputStream(png)))));
    assertThat(new com.google.zxing.qrcode.QRCodeReader().decode(bitmap).getText())
        .isEqualTo("ticketCode=abc|seat=A1");
  }

  @Test
  void emptyContentFails() {
    assertThatThrownBy(() -> service.generatePng("")).hasMessage("Generate QR failed");
  }
}
