package doan.cuoiky.nhom1.services.refund;

import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static doan.cuoiky.nhom1.support.TestFixtures.refund;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import com.paypal.api.payments.DetailedRefund;
import com.paypal.api.payments.RefundRequest;
import com.paypal.api.payments.Sale;
import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.PayPalRESTException;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;

class PayPalRefundServiceTest extends MockitoTestBase {
  @Mock APIContext apiContext;
  @Mock Sale sale;
  @InjectMocks PayPalRefundService service;
  private final Locale defaultLocale = Locale.getDefault();
  private Refund refund;

  @AfterEach
  void restoreLocale() {
    Locale.setDefault(defaultLocale);
  }

  @BeforeEach
  void setUp() {
    Locale.setDefault(Locale.US);
    Payment payment =
        payment(
            booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID),
            PaymentStatus.SUCCESS,
            PaymentMethod.PAYPAL);
    payment.setProviderResponseJson("{\"saleId\":\"SALE1\"}");
    refund = refund(payment, RefundStatus.APPROVED);
  }

  @ParameterizedTest
  @CsvSource({"completed,true", "pending,true", "failed,false"})
  void refundsInUsd(String state, boolean success) throws Exception {
    DetailedRefund result = new DetailedRefund();
    result.setState(state);
    ArgumentCaptor<RefundRequest> request = ArgumentCaptor.forClass(RefundRequest.class);
    when(sale.refund(eq(apiContext), request.capture())).thenReturn(result);
    try (MockedStatic<Sale> sales = mockStatic(Sale.class)) {
      sales.when(() -> Sale.get(apiContext, "SALE1")).thenReturn(sale);
      assertThat(service.processRefund(refund)).isEqualTo(success);
    }
    assertThat(request.getValue().getAmount().getCurrency()).isEqualTo("USD");
    assertThat(request.getValue().getAmount().getTotal()).isEqualTo("14.40");
  }

  @Test
  void amountUsesDotOnVietnameseMachine() throws Exception {
    Locale.setDefault(Locale.forLanguageTag("vi-VN"));
    refundsInUsd("completed", true);
  }

  @Test
  void paypalErrorMeansFailure() {
    try (MockedStatic<Sale> sales = mockStatic(Sale.class)) {
      sales
          .when(() -> Sale.get(apiContext, "SALE1"))
          .thenThrow(new PayPalRESTException("loi"), new IllegalStateException("loi"));
      assertThat(service.processRefund(refund)).isFalse();
      assertThat(service.processRefund(refund)).isFalse();
    }
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"{}", "{\"saleId\":null}", "hong"})
  void missingSaleIdMeansFailure(String json) {
    refund.getPayment().setProviderResponseJson(json);
    assertThat(service.processRefund(refund)).isFalse();
  }

  @Test
  void refundDetails() {
    var detail = new com.paypal.api.payments.Refund();
    try (var refunds = mockStatic(com.paypal.api.payments.Refund.class)) {
      refunds
          .when(() -> com.paypal.api.payments.Refund.get(apiContext, "R1"))
          .thenReturn(detail)
          .thenThrow(new PayPalRESTException("loi"));
      assertThat(service.getRefundDetails("R1")).isSameAs(detail);
      assertThatThrownBy(() -> service.getRefundDetails("R1"))
          .hasMessage("Failed to get refund details");
    }
  }
}
