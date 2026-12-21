package doan.cuoiky.nhom1.facade.refund;

import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static doan.cuoiky.nhom1.support.TestFixtures.refund;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.refund.RefundMapper;
import doan.cuoiky.nhom1.dtos.request.refund.RefundProcessDTO;
import doan.cuoiky.nhom1.dtos.request.refund.RefundRequestDTO;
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
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mapstruct.factory.Mappers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

class RefundFacadeImplTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock RefundService refundService;
  @Mock PaymentService paymentService;
  @Mock BookingService bookingService;
  @Mock SeatInstanceService seatInstanceService;
  @Mock TicketService ticketService;
  @Mock VNPayRefundService vnPayRefundService;
  @Mock PayPalRefundService payPalRefundService;
  @Mock NotificationService notificationService;
  @Spy RefundMapper refundMapper = Mappers.getMapper(RefundMapper.class);
  @InjectMocks RefundFacadeImpl facade;

  private final Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);
  private final Payment payment = payment(booking, PaymentStatus.SUCCESS, PaymentMethod.VN_PAY);
  private final Refund refund = refund(payment, RefundStatus.PENDING);
  private final User owner = booking.getUser();
  private final User admin = user(9, "admin@test.vn", "ADMIN");

  @Test
  void ownerRequestsRefund() {
    loginAs(facade, userRepository, owner);
    when(bookingService.getBookingOrThrow(1L)).thenReturn(booking);
    when(paymentService.getPaymentByBookingIdOrThrow(1L)).thenReturn(payment);
    when(refundService.createRefundRequest(booking, payment, owner, "ban", null))
        .thenReturn(refund);
    var response = facade.requestRefund(1L, new RefundRequestDTO("ban", null));
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getData().getApprovedAmount()).isEqualByComparingTo("360000");
    verify(notificationService).sendRefundRequested(refund);
  }

  @Test
  void otherUsersGet403() {
    loginAs(facade, userRepository, user(2, "khac@test.vn"));
    when(bookingService.getBookingOrThrow(1L)).thenReturn(booking);
    when(refundService.getRefundOrThrow(90L)).thenReturn(refund);
    assertThat(facade.requestRefund(1L, new RefundRequestDTO()).getStatus()).isEqualTo(403);
    assertThat(facade.getRefundsByBooking(1L).getStatus()).isEqualTo(403);
    assertThat(facade.getRefundDetail(90L).getStatus()).isEqualTo(403);
    verify(refundService, never()).createRefundRequest(any(), any(), any(), any(), any());
  }

  @Test
  void ownerReadsRefunds() {
    loginAs(facade, userRepository, owner);
    when(bookingService.getBookingOrThrow(1L)).thenReturn(booking);
    when(refundService.getRefundOrThrow(90L)).thenReturn(refund);
    when(refundService.getRefundsByBookingId(1L)).thenReturn(List.of(refund));
    when(refundService.getRefundsByUserId(1L)).thenReturn(List.of(refund));
    assertThat(facade.getRefundDetail(90L).getData().getId()).isEqualTo(90L);
    assertThat(facade.getRefundsByBooking(1L).getData()).hasSize(1);
    assertThat(facade.getUserRefunds().getData()).hasSize(1);
  }

  @Test
  void adminCanReadRefundOfClient() {
    loginAs(facade, userRepository, admin);
    when(refundService.getRefundOrThrow(90L)).thenReturn(refund);
    assertThat(facade.getRefundDetail(90L).getStatus()).isEqualTo(200);
  }

  @ParameterizedTest
  @EnumSource(PaymentMethod.class)
  void approvedRefundCancelsBooking(PaymentMethod method) {
    loginAs(facade, userRepository, admin);
    payment.setPaymentMethod(method);
    when(refundService.getRefundOrThrow(90L)).thenReturn(refund);
    lenient().when(vnPayRefundService.processRefund(refund, "ip")).thenReturn(true);
    lenient().when(payPalRefundService.processRefund(refund)).thenReturn(true);
    assertThat(facade.processRefund(90L, new RefundProcessDTO(true, null), "ip").getStatus())
        .isEqualTo(200);
    verify(refundService).approveRefund(refund, admin);
    verify(refundService).completeRefund(refund);
    verify(bookingService).cancel(booking);
    verify(seatInstanceService).releaseSeats(booking);
    verify(ticketService).invalidateTickets(booking);
  }

  @Test
  void providerFailureKeepsBooking() {
    loginAs(facade, userRepository, admin);
    when(refundService.getRefundOrThrow(90L)).thenReturn(refund);
    assertThat(facade.processRefund(90L, new RefundProcessDTO(true, null), "ip").getStatus())
        .isEqualTo(500);
    verify(refundService).failRefund(eq(refund), anyString());
    verifyNoInteractions(bookingService, seatInstanceService, ticketService);
  }

  @Test
  void rejectedRefund() {
    loginAs(facade, userRepository, admin);
    when(refundService.getRefundOrThrow(90L)).thenReturn(refund);
    assertThat(facade.processRefund(90L, new RefundProcessDTO(false, "sai"), "ip").getStatus())
        .isEqualTo(200);
    verify(refundService).rejectRefund(refund, admin, "sai");
    verify(notificationService).sendRefundRejected(refund);
    verifyNoInteractions(vnPayRefundService, payPalRefundService, bookingService);
  }
}
