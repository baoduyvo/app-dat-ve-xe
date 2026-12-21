package doan.cuoiky.nhom1.services.payment;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.repositories.PaymentRepository;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.payment.PaymentErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

class PaymentServiceTest extends MockitoTestBase {
  @Mock PaymentRepository repository;
  @Spy ObjectMapper objectMapper = new ObjectMapper();
  @InjectMocks PaymentService service;

  private final Payment payment =
      payment(
          booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID),
          PaymentStatus.PENDING,
          PaymentMethod.VN_PAY);

  @Test
  void findsPaymentOrFails() {
    when(repository.findById(70L)).thenReturn(Optional.of(payment));
    when(repository.findFirstByBookingIdOrderByCreatedAtDesc(1L)).thenReturn(Optional.of(payment));
    assertThat(service.getPaymentOrThrow(70L)).isSameAs(payment);
    assertThat(service.getPaymentByBookingIdOrThrow(1L)).isSameAs(payment);
    assertBusinessError(
        PaymentErrorCode.PAYMENT_NOT_FOUND.get(), () -> service.getPaymentOrThrow(9L));
    assertBusinessError(
        PaymentErrorCode.PAYMENT_NOT_FOUND.get(), () -> service.getPaymentByBookingIdOrThrow(9L));
  }

  @ParameterizedTest
  @ValueSource(strings = {"vnp_TransactionNo", "transactionNo", "saleId"})
  void markSuccessStoresProviderTransaction(String key) {
    service.markSuccess(payment, Map.of(key, "TX1"));
    assertThat(payment.getStatus()).isEqualTo(PaymentStatus.SUCCESS);
    assertThat(payment.getPaidAt()).isNotNull();
    assertThat(payment.getProviderTransactionId()).isEqualTo("TX1");
    assertThat(payment.getProviderResponseJson()).contains("TX1");
    verify(repository).save(payment);
  }

  @Test
  void markSuccessWithoutTransactionIdKeepsOldOne() {
    payment.setProviderTransactionId("CU");
    service.markSuccess(payment, Map.of());
    assertThat(payment.getProviderTransactionId()).isEqualTo("CU");
  }

  @Test
  void markSuccessTwiceDoesNothing() {
    payment.setStatus(PaymentStatus.SUCCESS);
    service.markSuccess(payment, Map.of("saleId", "TX2"));
    assertThat(payment.getProviderTransactionId()).isNull();
    verify(repository, never()).save(any());
  }

  @Test
  void markFailedStoresErrorCode() {
    service.markFailed(payment, Map.of("vnp_ResponseCode", "24"));
    assertThat(payment.getStatus()).isEqualTo(PaymentStatus.FAILED);
    assertThat(payment.getErrorCode()).isEqualTo("24");
    service.markFailed(payment, Map.of("errorCode", "khac"));
    assertThat(payment.getErrorCode()).isEqualTo("24");
    verify(repository, times(1)).save(payment);
  }

  @Test
  void unserializableDataIsStoredAsEmptyJson() throws Exception {
    doThrow(new JsonProcessingException("loi") {}).when(objectMapper).writeValueAsString(any());
    service.markFailed(payment, Map.of());
    assertThat(payment.getErrorCode()).isNull();
    assertThat(payment.getProviderResponseJson()).isEqualTo("{}");
  }
}
