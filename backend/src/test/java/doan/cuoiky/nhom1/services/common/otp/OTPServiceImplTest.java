package doan.cuoiky.nhom1.services.common.otp;

import static org.assertj.core.api.Assertions.assertThat;

import doan.cuoiky.nhom1.configs.properties.OTPProperties;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class OTPServiceImplTest {
  private static final String PHONE = "0900000001";
  private final OTPProperties properties = new OTPProperties();
  private final OTPServiceImpl service = new OTPServiceImpl(properties);

  @Test
  void generatesSixDigits() {
    assertThat(service.generateOTP()).matches("\\d{6}");
    properties.setLength(4);
    assertThat(service.generateOTP()).matches("\\d{4}");
  }

  @Test
  void correctOtpWorksOnce() {
    service.storeOTP(PHONE, "123456");
    assertThat(service.verifyOTP(PHONE, "000000")).isFalse();
    assertThat(service.verifyOTP(PHONE, "123456")).isTrue();
    assertThat(service.verifyOTP(PHONE, "123456")).isFalse();
  }

  @Test
  void expiredOtpIsRejected() {
    properties.setExpiryMinutes(-1);
    service.storeOTP(PHONE, "123456");
    assertThat(service.verifyOTP(PHONE, "123456")).isFalse();
  }

  @Test
  void blocksAfterThreeFailuresInARow() {
    assertThat(service.isPhoneBlocked(PHONE)).isFalse();
    for (int i = 0; i < 3; i++) {
      service.incrementFailedAttempts(PHONE);
    }
    assertThat(service.isPhoneBlocked(PHONE)).isTrue();
    assertThat(service.isPhoneBlocked("0900000002")).isFalse();
  }

  @Test
  void blockEndsAfterOneHour() {
    for (int i = 0; i < 3; i++) {
      service.incrementFailedAttempts(PHONE);
    }
    Map<?, ?> store = (Map<?, ?>) ReflectionTestUtils.getField(service, "failedAttemptsStore");
    ReflectionTestUtils.setField(store.get(PHONE), "blockUntil", 1L);
    assertThat(service.isPhoneBlocked(PHONE)).isFalse();
    assertThat(store).isEmpty();
  }

  @Test
  void clearRemovesOtp() {
    service.storeOTP(PHONE, "123456");
    service.clearOTP(PHONE);
    assertThat(service.verifyOTP(PHONE, "123456")).isFalse();
  }
}
