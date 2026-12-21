package doan.cuoiky.nhom1.services.common.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import doan.cuoiky.nhom1.configs.AsyncConfig;
import doan.cuoiky.nhom1.shared.error.common.EmailErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

/** Chạy với Spring thật (transaction giả, không cần database) để kiểm tra thời điểm gửi email. */
@SpringJUnitConfig(AccountEmailListenerTest.Config.class)
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class AccountEmailListenerTest {

  private static final VerificationEmailEvent VERIFICATION =
      new VerificationEmailEvent("a@test.vn", "An", "123456");
  private static final WelcomeEmailEvent WELCOME = new WelcomeEmailEvent("a@test.vn", "An");

  private final ApplicationEventPublisher publisher;
  private final PlatformTransactionManager transactionManager;
  private final EmailService emailService;
  private final ThreadPoolTaskExecutor emailExecutor;

  AccountEmailListenerTest(
      ApplicationEventPublisher publisher,
      PlatformTransactionManager transactionManager,
      EmailService emailService,
      ThreadPoolTaskExecutor emailExecutor) {
    this.publisher = publisher;
    this.transactionManager = transactionManager;
    this.emailService = emailService;
    this.emailExecutor = emailExecutor;
  }

  @BeforeEach
  void setUp() {
    reset(emailService);
  }

  @Test
  void sendsOnlyAfterCommit() {
    inTransaction(
        () -> {
          publisher.publishEvent(VERIFICATION);
          publisher.publishEvent(WELCOME);
          assertThat(emailExecutor.getThreadPoolExecutor().getQueue()).isEmpty();
          verifyNoInteractions(emailService);
        });
    verify(emailService, timeout(5000)).sendVerificationEmail("a@test.vn", "An", "123456");
    verify(emailService, timeout(5000)).sendWelcomeEmail("a@test.vn", "An");
  }

  @Test
  void rollbackSendsNothing() {
    long before = emailExecutor.getThreadPoolExecutor().getTaskCount();
    new TransactionTemplate(transactionManager)
        .executeWithoutResult(
            status -> {
              publisher.publishEvent(VERIFICATION);
              status.setRollbackOnly();
            });
    assertThat(emailExecutor.getThreadPoolExecutor().getTaskCount()).isEqualTo(before);
    verifyNoInteractions(emailService);
  }

  @Test
  void slowEmailServerDoesNotBlockTheCaller() throws Exception {
    CompletableFuture<Void> release = new CompletableFuture<>();
    CompletableFuture<String> thread = new CompletableFuture<>();
    doAnswer(
            call -> {
              thread.complete(Thread.currentThread().getName());
              return release.get(5, TimeUnit.SECONDS);
            })
        .when(emailService)
        .sendVerificationEmail(any(), any(), any());

    inTransaction(() -> publisher.publishEvent(VERIFICATION));

    // Tới được đây khi email vẫn đang gửi nghĩa là nơi gọi không phải chờ
    assertThat(thread.get(5, TimeUnit.SECONDS)).startsWith("vexeviet-email-");
    assertThat(release).isNotDone();
    release.complete(null);
  }

  @Test
  void emailFailureIsSwallowed() {
    BusinessException failure = new BusinessException(EmailErrorCode.EMAIL_SEND_FAILED.get());
    doThrow(failure).when(emailService).sendVerificationEmail(any(), any(), any());
    doThrow(failure).when(emailService).sendWelcomeEmail(any(), any());
    AccountEmailListener listener = new AccountEmailListener(emailService);
    assertThatCode(() -> listener.onVerificationEmail(VERIFICATION)).doesNotThrowAnyException();
    assertThatCode(() -> listener.onWelcomeEmail(WELCOME)).doesNotThrowAnyException();
  }

  @Test
  void otpIsNotPrinted() {
    assertThat(VERIFICATION.toString()).contains("a@test.vn").doesNotContain("123456");
  }

  private void inTransaction(Runnable work) {
    new TransactionTemplate(transactionManager).executeWithoutResult(status -> work.run());
  }

  @Configuration
  @EnableAsync
  @EnableTransactionManagement
  @Import({AsyncConfig.class, AccountEmailListener.class})
  static class Config {
    @Bean
    EmailService emailService() {
      return mock(EmailService.class);
    }

    @Bean
    PlatformTransactionManager transactionManager() {
      return new AbstractPlatformTransactionManager() {
        @Override
        protected Object doGetTransaction() {
          return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {}

        @Override
        protected void doCommit(DefaultTransactionStatus status) {}

        @Override
        protected void doRollback(DefaultTransactionStatus status) {}
      };
    }
  }
}
