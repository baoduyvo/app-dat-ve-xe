package doan.cuoiky.nhom1.services.payment;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockConstruction;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.paypal.api.payments.Amount;
import com.paypal.api.payments.Links;
import com.paypal.api.payments.Transaction;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;
import doan.cuoiky.nhom1.configs.properties.PayPalProperties;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.repositories.PaymentRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.payment.PaymentErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedConstruction;

class PayPalPaymentServiceTest extends MockitoTestBase {
  @Mock APIContext apiContext;
  @Mock PaymentRepository repository;
  private final PayPalProperties properties = new PayPalProperties();
  private final Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
  private PayPalPaymentService service;

  @BeforeEach
  void setUp() {
    properties.setReturnUrl("http://app.test/ok");
    properties.setCancelUrl("http://app.test/cancel");
    service = new PayPalPaymentService(apiContext, properties, repository);
    lenient().when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
  }

  @Test
  void createReturnsApprovalUrlAndConvertsToUsd() {
    try (var payments = created(link("self", "http://x"), link("approval_url", "http://duyet"))) {
      String url = service.createPayPalPayment(booking, new BigDecimal("400000"), "Ve xe");
      assertThat(url).isEqualTo("http://duyet");

      var paypal = payments.constructed().get(0);
      ArgumentCaptor<List<Transaction>> transactions = ArgumentCaptor.captor();
      verify(paypal).setTransactions(transactions.capture());
      Amount amount = transactions.getValue().get(0).getAmount();
      assertThat(amount.getTotal()).isEqualTo("16.00");
      assertThat(amount.getCurrency()).isEqualTo("USD");
      verify(paypal)
          .setRedirectUrls(
              argThat(
                  urls ->
                      urls.getCancelUrl().equals("http://app.test/cancel?bookingId=1")
                          && urls.getReturnUrl().contains("bookingId=1&paypalAmount=16.00")));
    }
    ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
    verify(repository, times(2)).save(saved.capture());
    assertThat(saved.getValue().getProviderTransactionId()).isEqualTo("PAY1");
    assertThat(saved.getValue().getPaymentMethod()).isEqualTo(PaymentMethod.PAYPAL);
    assertThat(saved.getValue().getStatus()).isEqualTo(PaymentStatus.PENDING);
  }

  @Test
  void createFailsWithoutApprovalLink() {
    try (var payments = created(link("self", "http://x"))) {
      assertBusinessError(
          PaymentErrorCode.PAYMENT_URL_GENERATION_FAILED.get(),
          () -> service.createPayPalPayment(booking, new BigDecimal("400000"), "Ve xe"));
    }
  }

  @Test
  void paypalErrorOnCreate() {
    try (var payments =
        mockConstruction(
            com.paypal.api.payments.Payment.class,
            (mock, context) ->
                when(mock.create(apiContext)).thenThrow(new PayPalRESTException("loi")))) {
      assertBusinessError(
          PaymentErrorCode.PAYMENT_PROVIDER_ERROR.get(),
          () -> service.createPayPalPayment(booking, new BigDecimal("400000"), "Ve xe"));
    }
  }

  @Test
  void execute() {
    var executed = new com.paypal.api.payments.Payment();
    try (var payments =
        mockConstruction(
            com.paypal.api.payments.Payment.class,
            (mock, context) ->
                when(mock.execute(eq(apiContext), argThat(e -> "PAYER".equals(e.getPayerId()))))
                    .thenReturn(executed)
                    .thenThrow(new PayPalRESTException("loi")))) {
      assertThat(service.executePayment("PAY1", "PAYER")).isSameAs(executed);
      verify(payments.constructed().get(0)).setId("PAY1");
    }
    try (var payments =
        mockConstruction(
            com.paypal.api.payments.Payment.class,
            (mock, context) ->
                when(mock.execute(any(APIContext.class), any()))
                    .thenThrow(new PayPalRESTException("loi")))) {
      assertBusinessError(
          PaymentErrorCode.PAYMENT_EXECUTION_FAILED.get(),
          () -> service.executePayment("PAY1", "PAYER"));
    }
  }

  @Test
  void details() {
    var detail = new com.paypal.api.payments.Payment();
    try (var payments = mockStatic(com.paypal.api.payments.Payment.class)) {
      payments
          .when(() -> com.paypal.api.payments.Payment.get(apiContext, "PAY1"))
          .thenReturn(detail)
          .thenThrow(new PayPalRESTException("loi"));
      assertThat(service.getPaymentDetails("PAY1")).isSameAs(detail);
      assertBusinessError(
          PaymentErrorCode.PAYMENT_NOT_FOUND.get(), () -> service.getPaymentDetails("PAY1"));
    }
  }

  private MockedConstruction<com.paypal.api.payments.Payment> created(Links... links) {
    com.paypal.api.payments.Payment result = mock(com.paypal.api.payments.Payment.class);
    when(result.getId()).thenReturn("PAY1");
    when(result.getLinks()).thenReturn(List.of(links));
    return mockConstruction(
        com.paypal.api.payments.Payment.class,
        (mock, context) -> when(mock.create(apiContext)).thenReturn(result));
  }

  private static Links link(String rel, String href) {
    Links link = new Links();
    link.setRel(rel);
    link.setHref(href);
    return link;
  }
}
