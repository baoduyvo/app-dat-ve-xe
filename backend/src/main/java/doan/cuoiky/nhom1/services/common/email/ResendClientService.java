package doan.cuoiky.nhom1.services.common.email;

import doan.cuoiky.nhom1.configs.properties.BaseUrlProperties;
import doan.cuoiky.nhom1.configs.properties.EmailProperties;
import doan.cuoiky.nhom1.configs.properties.ResendProperties;
import doan.cuoiky.nhom1.shared.constant.EmailTemplateConst;
import doan.cuoiky.nhom1.shared.error.common.EmailErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.reactive.function.client.WebClient;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@RequiredArgsConstructor
@Slf4j
public class ResendClientService implements EmailService {

  private final WebClient webClient;
  private final ResendProperties resendProperties;
  private final EmailProperties emailProperties;
  private final BaseUrlProperties baseUrlProperties;
  private final TemplateEngine templateEngine;

  private void sendHtmlEmail(String to, String subject, String html) {
    try {
      webClient
          .post()
          .uri("/emails")
          .header("Authorization", "Bearer " + resendProperties.getApiKey())
          .bodyValue(
              Map.of(
                  "from",
                  emailProperties.getFromName() + " <" + emailProperties.getFrom() + ">",
                  "to",
                  List.of(to),
                  "subject",
                  subject,
                  "html",
                  html))
          .retrieve()
          .bodyToMono(String.class)
          .block();
    } catch (Exception e) {
      log.error("Failed to send email via Resend to: {}", to, e);
      throw new BusinessException(EmailErrorCode.EMAIL_SEND_FAILED.get());
    }
  }

  @Override
  public void sendVerificationEmail(String toEmail, String fullName, String otp) {

    try {
      Context context = new Context();
      context.setVariable("fullName", fullName);
      context.setVariable("otpCode", otp);
      context.setVariable("expiryHours", 24);

      String htmlContent = templateEngine.process("email/verification", context);

      sendHtmlEmail(toEmail, EmailTemplateConst.VERIFY_EMAIL_TITLE, htmlContent);
    } catch (Exception e) {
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
      throw new BusinessException(EmailErrorCode.EMAIL_SEND_FAILED.get());
    }
  }
}
