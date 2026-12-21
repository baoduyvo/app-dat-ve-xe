package doan.cuoiky.nhom1.services.refund;

import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static doan.cuoiky.nhom1.support.TestFixtures.refund;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.configs.integrations.vn_pay.VNPayVerifier;
import doan.cuoiky.nhom1.configs.properties.VNPayProperties;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

class VNPayRefundServiceTest extends MockitoTestBase {
  @Mock RestTemplate restTemplate;
  private final VNPayProperties properties = new VNPayProperties();
  private VNPayRefundService service;
  private Refund refund;

  @BeforeEach
  void setUp() {
    properties.setTmnCode("TMN");
    properties.setHashSecret("bi-mat");
    properties.setApiUrl("http://vnpay.test/refund");
    service =
        new VNPayRefundService(
            properties, new VNPayVerifier(properties), restTemplate, new ObjectMapper());
    Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);
    Payment payment = payment(booking, PaymentStatus.SUCCESS, PaymentMethod.VN_PAY);
    payment.setProviderTransactionId("TX1");
    payment.setProviderResponseJson("{\"vnp_PayDate\":\"20260101120000\"}");
    refund = refund(payment, RefundStatus.APPROVED);
    refund.setProcessedByUser(user(9, "admin@test.vn"));
  }

  @Test
  void sendsSignedPartialRefund() {
    respond("{\"vnp_ResponseCode\":\"00\"}");
    assertThat(service.processRefund(refund, "1.2.3.4")).isTrue();
    assertThat(sentParams())
        .containsEntry("vnp_TransactionType", "03")
        .containsEntry("vnp_Amount", "36000000")
        .containsEntry("vnp_TransactionNo", "TX1")
        .containsEntry("vnp_TransactionDate", "20260101120000")
        .containsEntry("vnp_CreateBy", "admin@test.vn")
        .containsEntry("vnp_IpAddr", "1.2.3.4")
        .hasEntrySatisfying("vnp_SecureHash", hash -> assertThat(hash).hasSize(128));
  }

  @Test
  void fullRefundUsesType02() {
    refund.setApprovedAmount(refund.getRequestedAmount());
    respond("{\"vnp_ResponseCode\":\"00\"}");
    service.processRefund(refund, "1.2.3.4");
    assertThat(sentParams()).containsEntry("vnp_TransactionType", "02");
  }

  @ParameterizedTest
  @ValueSource(strings = {"{\"vnp_ResponseCode\":\"94\"}", "{}", "khong phai json"})
  void otherResponsesMeanFailure(String body) {
    respond(body);
    assertThat(service.processRefund(refund, "1.2.3.4")).isFalse();
  }

  @Test
  void unknownErrorCode99IsNotSuccess() {
    respond("{\"vnp_ResponseCode\":\"99\"}");
    assertThat(service.processRefund(refund, "1.2.3.4")).isFalse();
  }

  @Test
  void networkErrorMeansFailure() {
    when(restTemplate.postForEntity(anyString(), any(), eq(String.class)))
        .thenThrow(new ResourceAccessException("timeout"));
    assertThat(service.processRefund(refund, "1.2.3.4")).isFalse();
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"hong", "{}"})
  void missingPayDateIsSentEmpty(String providerJson) {
    refund.getPayment().setProviderResponseJson(providerJson);
    respond("{\"vnp_ResponseCode\":\"00\"}");
    service.processRefund(refund, "1.2.3.4");
    assertThat(sentParams()).containsEntry("vnp_TransactionDate", "");
  }

  private void respond(String body) {
    when(restTemplate.postForEntity(eq("http://vnpay.test/refund"), any(), eq(String.class)))
        .thenReturn(ResponseEntity.ok(body));
  }

  private Map<String, String> sentParams() {
    ArgumentCaptor<HttpEntity<Map<String, String>>> request = ArgumentCaptor.captor();
    verify(restTemplate).postForEntity(anyString(), request.capture(), eq(String.class));
    return request.getValue().getBody();
  }
}
