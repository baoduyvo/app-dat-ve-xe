package doan.cuoiky.nhom1.services.common.email;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.configs.properties.BaseUrlProperties;
import doan.cuoiky.nhom1.configs.properties.EmailProperties;
import doan.cuoiky.nhom1.shared.error.common.EmailErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.IContext;

class SMTPServiceImplTest extends MockitoTestBase {
  @Mock JavaMailSender mailSender;
  @Mock TemplateEngine templateEngine;
  private final MimeMessage message = new MimeMessage((Session) null);
  private SMTPServiceImpl service;

  @BeforeEach
  void setUp() {
    EmailProperties email = new EmailProperties();
    email.setFrom("no-reply@test.vn");
    email.setFromName("VeXeViet");
    BaseUrlProperties urls = new BaseUrlProperties();
    urls.setFrontend("http://app.test");
    service = new SMTPServiceImpl(mailSender, templateEngine, email, urls);
  }

  static Stream<Arguments> emails() {
    return EmailCases.all();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("emails")
  void sendsEachEmail(
      String template, Consumer<EmailService> send, String subject, String key, Object value)
      throws Exception {
    when(mailSender.createMimeMessage()).thenReturn(message);
    ArgumentCaptor<IContext> context = ArgumentCaptor.forClass(IContext.class);
    when(templateEngine.process(eq(template), context.capture())).thenReturn("<p>noi dung</p>");

    send.accept(service);

    verify(mailSender).send(message);
    assertThat(message.getSubject()).isEqualTo(subject);
    assertThat(message.getAllRecipients()[0]).hasToString("a@test.vn");
    assertThat(message.getFrom()[0].toString()).contains("no-reply@test.vn");
    assertThat(context.getValue().getVariable("fullName")).isEqualTo("An");
    assertThat(context.getValue().getVariable(key)).isEqualTo(value);
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("emails")
  void failureBecomesBusinessError(
      String template, Consumer<EmailService> send, String subject, String key, Object value) {
    when(mailSender.createMimeMessage()).thenReturn(message);
    when(templateEngine.process(eq(template), any(IContext.class))).thenReturn("x");
    doThrow(new MailSendException("loi")).when(mailSender).send(message);
    assertBusinessError(EmailErrorCode.EMAIL_SEND_FAILED.get(), () -> send.accept(service));
  }
}
