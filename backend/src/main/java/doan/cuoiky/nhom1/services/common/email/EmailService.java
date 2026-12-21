package doan.cuoiky.nhom1.services.common.email;

public interface EmailService {

  void sendVerificationEmail(String toEmail, String fullName, String verificationToken);

  void sendWelcomeEmail(String toEmail, String fullName);

  void sendPasswordResetEmail(String toEmail, String fullName, String resetToken);

  void sendEmailChangeVerification(String toEmail, String fullName, String verificationCode);

  void sendPhoneChangeVerification(String toEmail, String fullName, String verificationCode);
}
