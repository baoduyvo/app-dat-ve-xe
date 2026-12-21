package doan.cuoiky.nhom1.services.payment;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static doan.cuoiky.nhom1.support.TestFixtures.seat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.configs.integrations.vn_pay.VNPayVerifier;
import doan.cuoiky.nhom1.configs.properties.VNPayProperties;
import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.repositories.PaymentRepository;
import doan.cuoiky.nhom1.dtos.request.payment.PaymentRequestDTO;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.shared.error.booking.SeatErrorCode;
import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import doan.cuoiky.nhom1.shared.error.payment.PaymentErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;

class VNPayPaymentServiceTest extends MockitoTestBase {
  @Mock PaymentRepository repository;
  private final VNPayProperties properties = new VNPayProperties();
  private final Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
  private VNPayVerifier verifier;
  private VNPayPaymentService service;

  @BeforeEach
  void setUp() {
    properties.setTmnCode("TMN");
    properties.setHashSecret("bi-mat");
    properties.setPaymentUrl("http://vnpay.test/pay");
    properties.setReturnUrl("http://app.test/callback");
    verifier = new VNPayVerifier(properties);
    service = new VNPayPaymentService(repository, properties, verifier, new ObjectMapper());
    SeatInstance seat = seat("A1", SeatInstancesStatus.HELD, "400000");
    seat.setHeldUntil(inHours(1));
    booking.getSeatInstances().add(seat);
  }

  @Test
  void buildsUrlWhoseSignatureCanBeVerified() {
    String url = service.buildVNPayUrl(booking, request(), "1.2.3.4");

    assertThat(url).startsWith("http://vnpay.test/pay?");
    Map<String, String> params = new HashMap<>();
    org.springframework.web.util.UriComponentsBuilder.fromUriString(url)
        .build()
        .getQueryParams()
        .toSingleValueMap()
        .forEach(
            (key, value) ->
                params.put(key, java.net.URLDecoder.decode(value, StandardCharsets.US_ASCII)));
    assertThat(params)
        .containsEntry("vnp_Amount", "40000000")
        .containsEntry("vnp_TxnRef", "1")
        .containsEntry("vnp_OrderInfo", "Ve xe A1")
        .containsEntry("vnp_IpAddr", "1.2.3.4");
    assertThat(verifier.verify(params)).isTrue();
  }

  @Test
  void savesPendingPayment() {
    service.buildVNPayUrl(booking, request(), "1.2.3.4");
    ArgumentCaptor<Payment> saved = ArgumentCaptor.forClass(Payment.class);
    verify(repository).save(saved.capture());
    assertThat(saved.getValue().getStatus()).isEqualTo(PaymentStatus.PENDING);
    assertThat(saved.getValue().getPaymentMethod()).isEqualTo(PaymentMethod.VN_PAY);
    assertThat(saved.getValue().getAmount()).isEqualByComparingTo("400000");
    assertThat(saved.getValue().getBooking()).isSameAs(booking);
  }

  @Test
  void bookingMustBePendingAndUnpaid() {
    booking.setPaymentStatus(TransactionStatus.PAID);
    assertRejected(BookingErrorCode.BOOKING_ALREADY_PAID.get());
    booking.setStatus(BookingStatus.CANCELLED);
    assertRejected(BookingErrorCode.BOOKING_NOT_PAYABLE.get());
  }

  @Test
  void previousPaymentBlocksUnlessFailed() {
    Payment previous = payment(booking, PaymentStatus.SUCCESS, PaymentMethod.VN_PAY);
    when(repository.findFirstByBookingIdOrderByCreatedAtDesc(1L)).thenReturn(Optional.of(previous));
    assertRejected(PaymentErrorCode.PAYMENT_ALREADY_COMPLETED.get());
    previous.setStatus(PaymentStatus.PENDING);
    assertRejected(PaymentErrorCode.PAYMENT_IN_PROGRESS.get());
    previous.setStatus(PaymentStatus.FAILED);
    assertThatCode(() -> service.validateCreatePayment(booking)).doesNotThrowAnyException();
  }

  @Test
  void seatsMustStillBeHeld() {
    SeatInstance seat = booking.getSeatInstances().get(0);
    seat.setHeldUntil(inHours(-1));
    assertRejected(SeatErrorCode.SEAT_HOLD_EXPIRED.get());
    seat.setHeldUntil(null);
    assertRejected(SeatErrorCode.SEAT_HOLD_EXPIRED.get());
    seat.setStatus(SeatInstancesStatus.AVAILABLE);
    assertRejected(SeatErrorCode.SEAT_NOT_HELD.get());
  }

  private void assertRejected(AbstractErrorCode expected) {
    assertBusinessError(expected, () -> service.validateCreatePayment(booking));
  }

  private static PaymentRequestDTO request() {
    return PaymentRequestDTO.builder()
        .bookingId(1L)
        .amount(400000L)
        .bookingInfo("Ve xe A1")
        .paymentMethod(PaymentMethod.VN_PAY)
        .build();
  }
}
