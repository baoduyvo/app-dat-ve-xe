package doan.cuoiky.nhom1.services.common.email;

import doan.cuoiky.nhom1.shared.constant.EmailTemplateConst;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

/** Năm loại email, dùng chung cho hai cách gửi (SMTP và Resend). */
final class EmailCases {

  private EmailCases() {}

  static Stream<Arguments> all() {
    return Stream.of(
        email(
            "email/verification",
            s -> s.sendVerificationEmail("a@test.vn", "An", "123456"),
            EmailTemplateConst.VERIFY_EMAIL_TITLE,
            "otpCode",
            "123456"),
        email(
            "email/welcome",
            s -> s.sendWelcomeEmail("a@test.vn", "An"),
            EmailTemplateConst.WELCOME_TITLE,
            "dashboardUrl",
            "http://app.test/dashboard"),
        email(
            "email/password-reset",
            s -> s.sendPasswordResetEmail("a@test.vn", "An", "654321"),
            EmailTemplateConst.RESET_PASSWORD_TITLE,
            "otpCode",
            "654321"),
        email(
            "email/email-change-verification",
            s -> s.sendEmailChangeVerification("a@test.vn", "An", "111111"),
            "Verify Your New Email - VeXeViet",
            "verificationCode",
            "111111"),
        email(
            "email/phone-change-verification",
            s -> s.sendPhoneChangeVerification("a@test.vn", "An", "222222"),
            "Verify Your Phone Number - VeXeViet",
            "verificationCode",
            "222222"));
  }

  private static Arguments email(
      String template, Consumer<EmailService> send, String subject, String key, Object value) {
    return Arguments.of(template, send, subject, key, value);
  }
}
