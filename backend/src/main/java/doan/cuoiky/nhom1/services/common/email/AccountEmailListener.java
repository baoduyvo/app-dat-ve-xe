package doan.cuoiky.nhom1.services.common.email;

import doan.cuoiky.nhom1.configs.AsyncConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Gửi email tài khoản ở luồng nền, chỉ sau khi transaction đã commit. Gửi lỗi chỉ ghi log: tài
 * khoản vẫn được tạo và khách có thể yêu cầu gửi lại mã.
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class AccountEmailListener {

  private final EmailService emailService;

  @Async(AsyncConfig.EMAIL_EXECUTOR)
  @TransactionalEventListener
  public void onVerificationEmail(VerificationEmailEvent event) {
    try {
      emailService.sendVerificationEmail(event.email(), event.fullName(), event.otp());
    } catch (Exception e) {
      log.warn("Verification email was not delivered to: {}", event.email());
    }
  }

  @Async(AsyncConfig.EMAIL_EXECUTOR)
  @TransactionalEventListener
  public void onWelcomeEmail(WelcomeEmailEvent event) {
    try {
      emailService.sendWelcomeEmail(event.email(), event.fullName());
    } catch (Exception e) {
      log.warn("Welcome email was not delivered to: {}", event.email());
    }
  }
}
