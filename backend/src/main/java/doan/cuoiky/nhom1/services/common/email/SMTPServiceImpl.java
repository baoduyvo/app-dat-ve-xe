package doan.cuoiky.nhom1.services.common.email;

import doan.cuoiky.nhom1.configs.properties.BaseUrlProperties;
import doan.cuoiky.nhom1.configs.properties.EmailProperties;
import doan.cuoiky.nhom1.shared.constant.EmailTemplateConst;
import doan.cuoiky.nhom1.shared.error.common.EmailErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@Slf4j
@RequiredArgsConstructor
public class SMTPServiceImpl implements EmailService {

  private final JavaMailSender mailSender;
  private final TemplateEngine templateEngine;

  private final EmailProperties emailProperties;
  private final BaseUrlProperties baseUrlProperties;

  @Override
  public void sendVerificationEmail(String toEmail, String fullName, String otp) {

    try {
      Context context = new Context();
      context.setVariable("fullName", fullName);
      context.setVariable("otpCode", otp);
      context.setVariable("expiryHours", 24);

      String htmlContent = templateEngine.process("email/verification", context);
      sendHtmlEmail(toEmail, EmailTemplateConst.VERIFY_EMAIL_TITLE, htmlContent);

      log.info("Verification email sent successfully to: {}", toEmail);
    } catch (Exception e) {
      log.error("Failed to send verification email to: {}", toEmail, e);
      throw new BusinessException(EmailErrorCode.EMAIL_SEND_FAILED.get());
    }
  }

  @Override
  public void sendWelcomeEmail(String toEmail, String fullName) {
    try {
      Context context = new Context();
      context.setVariable("fullName", fullName);
      context.setVariable("dashboardUrl", baseUrlProperties.getFrontend() + "/dashboard");

      String htmlContent = templateEngine.process("email/welcome", context);

      sendHtmlEmail(toEmail, EmailTemplateConst.WELCOME_TITLE, htmlContent);
    } catch (Exception e) {
      log.error("Failed to send welcome email to: {}", toEmail, e);
      throw new BusinessException(EmailErrorCode.EMAIL_SEND_FAILED.get());
    }
  }

  @Override
  public void sendPasswordResetEmail(String toEmail, String fullName, String otpCode) {
    try {
      Context context = new Context();
      context.setVariable("fullName", fullName);
      context.setVariable("otpCode", otpCode);
      context.setVariable("expiryMinutes", 15);

      String htmlContent = templateEngine.process("email/password-reset", context);

      sendHtmlEmail(toEmail, EmailTemplateConst.RESET_PASSWORD_TITLE, htmlContent);
    } catch (Exception e) {
      throw new BusinessException(EmailErrorCode.EMAIL_SEND_FAILED.get());
    }
  }

  /** Helper method to send HTML email */
  private void sendHtmlEmail(String to, String subject, String htmlContent)
      throws MessagingException {
    MimeMessage message = mailSender.createMimeMessage();
    MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

    try {
      helper.setFrom(emailProperties.getFrom(), emailProperties.getFromName());
      helper.setTo(to);
      helper.setSubject(subject);
      helper.setText(htmlContent, true);

      mailSender.send(message);
    } catch (Exception e) {
      log.error("Failed to send email to: {}", to, e);
      throw new BusinessException(EmailErrorCode.EMAIL_SEND_FAILED.get());
    }
  }

  @Override
  public void sendEmailChangeVerification(
      String toEmail, String fullName, String verificationCode) {
    try {
      Context context = new Context();
      context.setVariable("fullName", fullName);
      context.setVariable("verificationCode", verificationCode);
      context.setVariable("expiryMinutes", 15);

      String htmlContent = templateEngine.process("email/email-change-verification", context);

      sendHtmlEmail(toEmail, "Verify Your New Email - VeXeViet", htmlContent);
    } catch (Exception e) {
      log.error("Failed to send email change verification to: {}", toEmail, e);
      throw new BusinessException(EmailErrorCode.EMAIL_SEND_FAILED.get());
    }
  }

  @Override
  public void sendPhoneChangeVerification(
      String toEmail, String fullName, String verificationCode) {
    try {
      Context context = new Context();
      context.setVariable("fullName", fullName);
      context.setVariable("verificationCode", verificationCode);
      context.setVariable("expiryMinutes", 15);

      String htmlContent = templateEngine.process("email/phone-change-verification", context);

      sendHtmlEmail(toEmail, "Verify Your Phone Number - VeXeViet", htmlContent);
    } catch (Exception e) {
      log.error("Failed to send phone verification email to: {}", toEmail, e);
      throw new BusinessException(EmailErrorCode.EMAIL_SEND_FAILED.get());
    }
  }
}
