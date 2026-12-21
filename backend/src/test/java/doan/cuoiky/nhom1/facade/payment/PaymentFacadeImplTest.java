package doan.cuoiky.nhom1.facade.payment;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.paypal.api.payments.Amount;
import com.paypal.api.payments.RelatedResources;
import com.paypal.api.payments.Sale;
import com.paypal.api.payments.Transaction;
import doan.cuoiky.nhom1.configs.integrations.vn_pay.VNPayVerifier;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dtos.mapper.payment.PaymentMapper;
import doan.cuoiky.nhom1.dtos.request.payment.PaymentRequestDTO;
import doan.cuoiky.nhom1.services.booking.BookingService;
import doan.cuoiky.nhom1.services.payment.PayPalPaymentService;
import doan.cuoiky.nhom1.services.payment.PaymentService;
import doan.cuoiky.nhom1.services.payment.VNPayPaymentService;
import doan.cuoiky.nhom1.services.promotion.PromotionService;
import doan.cuoiky.nhom1.services.seat.SeatInstanceService;
import doan.cuoiky.nhom1.services.system.NotificationService;
import doan.cuoiky.nhom1.services.ticket.TicketService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.shared.error.payment.PaymentErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

class PaymentFacadeImplTest extends MockitoTestBase {
  @Mock VNPayPaymentService vnPayPaymentService;
  @Mock PayPalPaymentService payPalPaymentService;
  @Mock PaymentService paymentService;
  @Mock BookingService bookingService;
  @Mock SeatInstanceService seatInstanceService;
  @Mock TicketService ticketService;
  @Mock PromotionService promotionService;
  @Mock NotificationService notificationService;
  @Mock VNPayVerifier vnPayVerifier;
  @Mock ObjectMapper objectMapper;
  @Spy PaymentMapper paymentMapper = Mappers.getMapper(PaymentMapper.class);
  @InjectMocks PaymentFacadeImpl facade;

  private final Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
  private final Payment payment = payment(booking, PaymentStatus.PENDING, PaymentMethod.VN_PAY);

  @BeforeEach
  void setUp() {
    lenient().when(bookingService.getBookingOrThrow(1L)).thenReturn(booking);
    lenient().when(paymentService.getPaymentByBookingIdOrThrow(1L)).thenReturn(payment);
  }

  @Test
  void createsUrlForEachProvider() {
    PaymentRequestDTO request =
        PaymentRequestDTO.builder()
            .bookingId(1L)
            .amount(400000L)
            .bookingInfo("Ve xe")
            .paymentMethod(PaymentMethod.VN_PAY)
            .build();
    when(vnPayPaymentService.buildVNPayUrl(booking, request, "ip")).thenReturn("http://vnpay");
    when(payPalPaymentService.createPayPalPayment(booking, BigDecimal.valueOf(400000), "Ve xe"))
        .thenReturn("http://paypal");

    assertThat(facade.createPaymentUrl(request, "ip").getData().getUrl()).isEqualTo("http://vnpay");
    request.setPaymentMethod(PaymentMethod.PAYPAL);
    assertThat(facade.createPaymentUrl(request, "ip").getData().getUrl())
        .isEqualTo("http://paypal");
    request.setPaymentMethod(null);
    assertBusinessError(
        PaymentErrorCode.UNSUPPORTED_PAYMENT_METHOD.get(),
        () -> facade.createPaymentUrl(request, "ip"));
  }

  @Nested
  class VNPayCallback {

    @Test
    void invalidSignatureChangesNothing() {
      var response = facade.handleVNPayCallback(params("00", "40000000"));
      assertThat(response.getStatus()).isEqualTo(400);
      assertThat(response.getData().isValid()).isFalse();
      verifyNoInteractions(bookingService, paymentService);
    }

    @Test
    void successConfirmsBookingAndIssuesTickets() {
      when(vnPayVerifier.verify(any())).thenReturn(true);
      Map<String, String> params = params("00", "40000000");
      var data = facade.handleVNPayCallback(params).getData();
      assertThat(data.isSuccess()).isTrue();
      assertThat(data.getAmount()).isEqualTo(400000L);
      assertThat(data.getTransactionNo()).isEqualTo("TX1");
      verify(paymentService).markSuccess(payment, params);
      verifySuccessSteps();
    }

    @Test
    void repeatedCallbackIsIgnored() {
      when(vnPayVerifier.verify(any())).thenReturn(true);
      payment.setStatus(PaymentStatus.SUCCESS);
      assertThat(facade.handleVNPayCallback(params("00", "40000000")).getData().isSuccess())
          .isTrue();
      verify(bookingService, never()).confirm(any());
      verifyNoInteractions(ticketService, seatInstanceService);
    }

    @Test
    void wrongAmountIsRejected() {
      when(vnPayVerifier.verify(any())).thenReturn(true);
      assertBusinessError(
          PaymentErrorCode.INVALID_PAYMENT_AMOUNT.get(),
          () -> facade.handleVNPayCallback(params("00", "100")));
    }

    @Test
    void failureCancelsBookingAndReleasesSeats() {
      when(vnPayVerifier.verify(any())).thenReturn(true);
      var data = facade.handleVNPayCallback(params("24", "40000000")).getData();
      assertThat(data.getStatus()).isEqualTo(PaymentStatus.FAILED);
      assertThat(data.getMessage()).contains("24");
      verifyFailureSteps();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = "khong-phai-so")
    void invalidBookingIdIsNotFound(String txnRef) {
      when(vnPayVerifier.verify(any())).thenReturn(true);
      var notFound = new BusinessException(BookingErrorCode.BOOKING_NOT_FOUND.get());
      when(bookingService.getBookingOrThrow(0L)).thenThrow(notFound);
      Map<String, String> params = params("00", "1");
      params.put("vnp_TxnRef", txnRef);
      assertThatThrownBy(() -> facade.handleVNPayCallback(params)).isSameAs(notFound);
    }

    private Map<String, String> params(String code, String amount) {
      return new HashMap<>(
          Map.of(
              "vnp_ResponseCode",
              code,
              "vnp_TxnRef",
              "1",
              "vnp_Amount",
              amount,
              "vnp_TransactionNo",
              "TX1"));
    }
  }

  @Nested
  class PayPalCallback {

    @Test
    void approvedPaymentConfirmsBooking() throws Exception {
      when(objectMapper.writeValueAsString(any())).thenReturn("{json}");
      when(payPalPaymentService.executePayment("PAY1", "PAYER")).thenReturn(paypal("approved"));
      var response = facade.handlePayPalCallback("PAY1", "PAYER", 1L);
      assertThat(response.getStatus()).isEqualTo(200);
      assertThat(response.getData().getAmount()).isEqualTo(400000L);
      ArgumentCaptor<Map<String, String>> data = ArgumentCaptor.captor();
      verify(paymentService).markSuccess(eq(payment), data.capture());
      assertThat(data.getValue())
          .containsEntry("saleId", "SALE1")
          .containsEntry("currency", "USD")
          .containsEntry("fullResponse", "{json}");
      verifySuccessSteps();
    }

    @Test
    void otherStateCancelsBooking() throws Exception {
      when(objectMapper.writeValueAsString(any())).thenThrow(new JsonProcessingException("x") {});
      var result = paypal("failed");
      result.setTransactions(null);
      when(payPalPaymentService.executePayment("PAY1", "PAYER")).thenReturn(result);
      var response = facade.handlePayPalCallback("PAY1", "PAYER", 1L);
      assertThat(response.getStatus()).isEqualTo(400);
      assertThat(response.getData().getAmount()).isZero();
      verifyFailureSteps();
    }

    @Test
    void incompletePaypalDataIsTolerated() {
      var noAmount = paypal("failed");
      noAmount.getTransactions().get(0).setAmount(null);
      noAmount.getTransactions().get(0).setRelatedResources(List.of());
      var noSale = paypal("failed");
      noSale.getTransactions().get(0).getRelatedResources().get(0).setSale(null);
      var noResources = paypal("failed");
      noResources.getTransactions().get(0).setRelatedResources(null);
      var noTransactions = paypal("failed");
      noTransactions.setTransactions(List.of());
      when(payPalPaymentService.executePayment("PAY1", "PAYER"))
          .thenReturn(noAmount, noSale, noResources, noTransactions);
      for (int i = 0; i < 4; i++) {
        assertThat(facade.handlePayPalCallback("PAY1", "PAYER", 1L).getStatus()).isEqualTo(400);
      }
    }

    @Test
    void exceptionBecomes500() {
      when(payPalPaymentService.executePayment("PAY1", "PAYER"))
          .thenThrow(new IllegalStateException("hong"));
      var response = facade.handlePayPalCallback("PAY1", "PAYER", 1L);
      assertThat(response.getStatus()).isEqualTo(500);
      assertThat(response.getMessage()).contains("hong");
    }

    @Test
    void cancel() {
      var response = facade.handlePayPalCancel(1L);
      assertThat(response.getStatus()).isEqualTo(200);
      assertThat(response.getData().getMessage()).isEqualTo("Payment cancelled by user");
      verifyFailureSteps();

      when(bookingService.getBookingOrThrow(1L)).thenThrow(new IllegalStateException("hong"));
      assertThat(facade.handlePayPalCancel(1L).getStatus()).isEqualTo(500);
    }

    private com.paypal.api.payments.Payment paypal(String state) {
      Sale sale = new Sale();
      sale.setId("SALE1");
      RelatedResources resources = new RelatedResources();
      resources.setSale(sale);
      Transaction transaction = new Transaction();
      transaction.setAmount(new Amount("USD", "16.00"));
      transaction.setRelatedResources(List.of(resources));
      var result = new com.paypal.api.payments.Payment();
      result.setId("PAY1");
      result.setState(state);
      result.setTransactions(List.of(transaction));
      return result;
    }
  }

  @Test
  void details() {
    when(paymentService.getPaymentOrThrow(70L)).thenReturn(payment);
    assertThat(facade.getPaymentDetail(70L).getData().getAmount()).isEqualTo(400000L);
    assertThat(facade.getPaymentDetailByBookingId(1L).getData().getBookingCode())
        .isEqualTo("BKG-1");
  }

  private void verifySuccessSteps() {
    verify(bookingService).confirm(booking);
    verify(seatInstanceService).bookSeats(booking);
    verify(ticketService).generateTickets(booking);
    verify(promotionService).consumePromotions(booking);
    verify(notificationService).sendBookingConfirmed(booking);
  }

  private void verifyFailureSteps() {
    verify(paymentService).markFailed(eq(payment), any());
    verify(bookingService).cancel(booking);
    verify(seatInstanceService).releaseSeats(booking);
    verify(notificationService).sendPaymentFailed(booking);
    verifyNoInteractions(ticketService);
  }
}
