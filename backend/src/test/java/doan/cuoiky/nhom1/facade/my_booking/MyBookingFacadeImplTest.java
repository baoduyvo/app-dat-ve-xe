package doan.cuoiky.nhom1.facade.my_booking;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static doan.cuoiky.nhom1.support.TestFixtures.refund;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.entities.group6.Ticket;
import doan.cuoiky.nhom1.dao.repositories.BookingRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.booking.BookingMapper;
import doan.cuoiky.nhom1.dtos.request.my_booking.MyBookingFilterRequestDTO;
import doan.cuoiky.nhom1.services.booking.BookingService;
import doan.cuoiky.nhom1.services.payment.PaymentService;
import doan.cuoiky.nhom1.services.refund.PayPalRefundService;
import doan.cuoiky.nhom1.services.refund.RefundService;
import doan.cuoiky.nhom1.services.refund.VNPayRefundService;
import doan.cuoiky.nhom1.services.seat.SeatInstanceService;
import doan.cuoiky.nhom1.services.system.NotificationService;
import doan.cuoiky.nhom1.services.ticket.TicketService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.shared.error.common.AbstractErrorCode;
import doan.cuoiky.nhom1.shared.error.payment.RefundErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

class MyBookingFacadeImplTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock BookingRepository bookingRepository;
  @Mock RefundService refundService;
  @Mock VNPayRefundService vnPayRefundService;
  @Mock PayPalRefundService payPalRefundService;
  @Mock PaymentService paymentService;
  @Mock BookingService bookingService;
  @Mock SeatInstanceService seatInstanceService;
  @Mock TicketService ticketService;
  @Mock NotificationService notificationService;
  @Spy BookingMapper bookingMapper = Mappers.getMapper(BookingMapper.class);
  @InjectMocks MyBookingFacadeImpl facade;

  private final Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);

  @BeforeEach
  void setUp() {
    loginAs(facade, userRepository, booking.getUser());
    lenient().when(bookingRepository.findByIdAndUserId(1L, 1L)).thenReturn(Optional.of(booking));
    lenient()
        .when(refundService.calculateCancellationFee(eq(booking), any()))
        .thenReturn(new BigDecimal("40000"));
  }

  @Test
  void listAndDetail() {
    when(bookingRepository.findAll(any(Specification.class), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(booking)));
    assertThat(facade.getMyBookings(new MyBookingFilterRequestDTO()).getData())
        .extracting("bookingCode")
        .containsExactly("BKG-1");
    assertThat(facade.getMyBookingDetail(1L).getData().getBookingId()).isEqualTo(1L);
  }

  @Test
  void bookingOfAnotherUserIsNotFound() {
    var expected = BookingErrorCode.BOOKING_NOT_FOUND.get();
    assertBusinessError(expected, () -> facade.getMyBookingDetail(2L));
    assertBusinessError(expected, () -> facade.cancelMyBooking(2L, null, null, "ip"));
    assertBusinessError(expected, () -> facade.calculateCancellationFee(2L));
  }

  @ParameterizedTest
  @EnumSource(PaymentMethod.class)
  void cancelPaidBookingRefundsMinusFee(PaymentMethod method) {
    Refund refund = expectRefund(method);
    lenient().when(vnPayRefundService.processRefund(refund, "1.2.3.4")).thenReturn(true);
    lenient().when(payPalRefundService.processRefund(refund)).thenReturn(true);

    var data = facade.cancelMyBooking(1L, null, null, "1.2.3.4").getData();

    assertThat(data.getRefundAmount()).isEqualByComparingTo("360000");
    assertThat(data.getCancellationFee()).isEqualByComparingTo("40000");
    assertThat(data.getStatus()).isEqualTo(BookingStatus.CANCELLED);
    verify(refundService).completeRefund(refund);
    verify(bookingService).cancel(booking);
    verify(seatInstanceService).releaseSeats(booking);
    verify(ticketService).invalidateTickets(booking);
    verify(notificationService).sendBookingCancelled(booking);
  }

  @Test
  void failedRefundRaisesError() {
    Refund refund = expectRefund(PaymentMethod.VN_PAY);
    assertBusinessError(
        BookingErrorCode.BOOKING_CANCEL_FAILED.get(),
        () -> facade.cancelMyBooking(1L, "ly do", "mo ta", "1.2.3.4"));
    verify(refundService).failRefund(eq(refund), anyString());
    verify(refundService, never()).completeRefund(any());
  }

  @Test
  void unpaidBookingIsCancelledWithoutRefund() {
    booking.setPaymentStatus(TransactionStatus.UNPAID);
    var data = facade.cancelMyBooking(1L, null, null, "ip").getData();
    assertThat(data.getRefundAmount()).isEqualByComparingTo("0");
    verify(bookingService).cancel(booking);
    verify(seatInstanceService).releaseSeats(booking);
    verifyNoInteractions(refundService, vnPayRefundService, payPalRefundService);
  }

  @Test
  void cancelIsRejected() {
    when(refundService.calculateCancellationFee(eq(booking), any()))
        .thenReturn(new BigDecimal("400000"));
    assertCancelRejected(RefundErrorCode.NO_REFUND_AVAILABLE.get());
    booking.setTickets(List.of(Ticket.builder().isUsed(true).build()));
    assertCancelRejected(BookingErrorCode.BOOKING_HAS_USED_TICKETS.get());
    booking.setStatus(BookingStatus.PENDING);
    assertCancelRejected(BookingErrorCode.BOOKING_NOT_CANCELLABLE.get());
    booking.setStatus(BookingStatus.CANCELLED);
    assertCancelRejected(BookingErrorCode.BOOKING_ALREADY_CANCELLED.get());
    verifyNoInteractions(bookingService, seatInstanceService);
  }

  @Test
  void previewCancellationFee() {
    var data = facade.calculateCancellationFee(1L).getData();
    assertThat(data.getTotalAmount()).isEqualByComparingTo("400000");
    assertThat(data.getRefundAmount()).isEqualByComparingTo("360000");
    booking.setStatus(BookingStatus.PENDING);
    assertBusinessError(
        BookingErrorCode.BOOKING_NOT_CANCELLABLE.get(), () -> facade.calculateCancellationFee(1L));
  }

  private Refund expectRefund(PaymentMethod method) {
    Payment payment = payment(booking, PaymentStatus.SUCCESS, method);
    Refund refund = refund(payment, RefundStatus.APPROVED);
    when(paymentService.getPaymentByBookingIdOrThrow(1L)).thenReturn(payment);
    when(refundService.createAndAutoApproveRefund(
            eq(booking), eq(payment), any(), anyString(), anyString(), any(), any()))
        .thenReturn(refund);
    return refund;
  }

  private void assertCancelRejected(AbstractErrorCode expected) {
    assertBusinessError(expected, () -> facade.cancelMyBooking(1L, null, null, "ip"));
  }
}
