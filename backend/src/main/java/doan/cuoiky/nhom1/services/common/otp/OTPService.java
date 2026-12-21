package doan.cuoiky.nhom1.services.common.otp;

public interface OTPService {
  String generateOTP();

  void storeOTP(String phoneNumber, String otp);

  boolean verifyOTP(String phoneNumber, String otp);

  boolean isPhoneBlocked(String phoneNumber);

  void incrementFailedAttempts(String phoneNumber);

  void clearOTP(String phoneNumber);
}
