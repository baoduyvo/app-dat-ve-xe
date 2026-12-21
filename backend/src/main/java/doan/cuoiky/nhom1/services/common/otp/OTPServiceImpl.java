package doan.cuoiky.nhom1.services.common.otp;

import doan.cuoiky.nhom1.configs.properties.OTPProperties;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class OTPServiceImpl implements OTPService {

  private final OTPProperties otpProperties;

  private final SecureRandom secureRandom = new SecureRandom();

  // In-memory storage (for production, use Redis)
  private final Map<String, OTPData> otpStore = new ConcurrentHashMap<>();
  private final Map<String, FailedAttempts> failedAttemptsStore = new ConcurrentHashMap<>();

  @Override
  public String generateOTP() {
    StringBuilder otp = new StringBuilder();
    for (int i = 0; i < otpProperties.getLength(); i++) {
      otp.append(secureRandom.nextInt(10));
    }
    return otp.toString();
  }

  @Override
  public void storeOTP(String phoneNumber, String otp) {
    long expiryTime =
        Instant.now().plusSeconds((long) otpProperties.getExpiryMinutes() * 60).toEpochMilli();
    otpStore.put(phoneNumber, new OTPData(otp, expiryTime));
    log.info(
        "OTP stored for phone: {}, expires at: {}", phoneNumber, Instant.ofEpochMilli(expiryTime));
  }

  @Override
  public boolean verifyOTP(String phoneNumber, String otp) {
    OTPData otpData = otpStore.get(phoneNumber);

    if (otpData == null) {
      log.warn("No OTP found for phone: {}", phoneNumber);
      return false;
    }

    // Check expiry
    if (Instant.now().toEpochMilli() > otpData.expiryTime) {
      log.warn("OTP expired for phone: {}", phoneNumber);
      otpStore.remove(phoneNumber);
      return false;
    }

    // Verify OTP
    boolean isValid = otpData.otp.equals(otp);

    if (isValid) {
      log.info("OTP verified successfully for phone: {}", phoneNumber);
      clearOTP(phoneNumber);
      clearFailedAttempts(phoneNumber);
    } else {
      log.warn("Invalid OTP for phone: {}", phoneNumber);
      incrementFailedAttempts(phoneNumber);
    }

    return isValid;
  }

  @Override
  public boolean isPhoneBlocked(String phoneNumber) {
    FailedAttempts attempts = failedAttemptsStore.get(phoneNumber);

    if (attempts == null) {
      return false;
    }

    if (attempts.count < otpProperties.getMaxAttempts()) {
      return false;
    }

    // Check if block expired (1 hour)
    if (Instant.now().toEpochMilli() > attempts.blockUntil) {
      failedAttemptsStore.remove(phoneNumber);
      return false;
    }

    return true;
  }

  @Override
  public void incrementFailedAttempts(String phoneNumber) {
    FailedAttempts attempts =
        failedAttemptsStore.getOrDefault(phoneNumber, new FailedAttempts(0, 0));

    attempts.count++;

    if (attempts.count >= otpProperties.getMaxAttempts()) {
      // Block for 1 hour
      attempts.blockUntil = Instant.now().plusSeconds(3600).toEpochMilli();
      log.warn("Phone number blocked due to too many failed attempts: {}", phoneNumber);
    }

    failedAttemptsStore.put(phoneNumber, attempts);
  }

  @Override
  public void clearOTP(String phoneNumber) {
    otpStore.remove(phoneNumber);
    log.debug("OTP cleared for phone: {}", phoneNumber);
  }

  private void clearFailedAttempts(String phoneNumber) {
    failedAttemptsStore.remove(phoneNumber);
    log.debug("Failed attempts cleared for phone: {}", phoneNumber);
  }

  // Inner classes for data storage
  private static class OTPData {
    String otp;
    long expiryTime;

    OTPData(String otp, long expiryTime) {
      this.otp = otp;
      this.expiryTime = expiryTime;
    }
  }

  private static class FailedAttempts {
    int count;
    long blockUntil;

    FailedAttempts(int count, long blockUntil) {
      this.count = count;
      this.blockUntil = blockUntil;
    }
  }
}
