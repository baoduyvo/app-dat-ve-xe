package doan.cuoiky.nhom1.services.ticket;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.seat;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Ticket;
import doan.cuoiky.nhom1.dao.repositories.SeatInstanceRepository;
import doan.cuoiky.nhom1.dao.repositories.TicketRepository;
import doan.cuoiky.nhom1.services.common.storage.CloudinaryService;
import doan.cuoiky.nhom1.services.system.QrCodeService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.TicketErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class TicketServiceTest extends MockitoTestBase {
  @Mock TicketRepository ticketRepository;
  @Mock SeatInstanceRepository seatRepository;
  @Mock CloudinaryService cloudinaryService;
  @Mock QrCodeService qrCodeService;
  @InjectMocks TicketService service;

  private final Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);

  @Test
  void oneTicketPerSeat() {
    booking.setPassengerName("An");
    when(seatRepository.findByBookingId(1L))
        .thenReturn(
            List.of(
                seat("A1", SeatInstancesStatus.BOOKED, "1"),
                seat("A2", SeatInstancesStatus.BOOKED, "1")));
    when(qrCodeService.generatePng(anyString())).thenReturn(new byte[] {1});
    when(cloudinaryService.uploadFile(eq("tickets"), anyString(), any(), eq("image/png")))
        .thenReturn("http://qr.png");

    service.generateTickets(booking);

    ArgumentCaptor<List<Ticket>> saved = ArgumentCaptor.captor();
    verify(ticketRepository).saveAll(saved.capture());
    assertThat(saved.getValue()).extracting(Ticket::getSeatNumber).containsExactly("A1", "A2");
    assertThat(saved.getValue())
        .allSatisfy(
            ticket -> {
              assertThat(ticket.getQrCodeImageUrl()).isEqualTo("http://qr.png");
              assertThat(ticket.getIsUsed()).isFalse();
              assertThat(ticket.getPassengerName()).isEqualTo("An");
              assertThat(ticket.getQrCodeData())
                  .contains(ticket.getTicketCode(), "bookingId=1", ticket.getSeatNumber());
            });
  }

  @Test
  void failsWithoutSeats() {
    assertThatThrownBy(() -> service.generateTickets(booking))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void savesNothingWhenQrFails() {
    when(seatRepository.findByBookingId(1L))
        .thenReturn(List.of(seat("A1", SeatInstancesStatus.BOOKED, "1")));
    when(qrCodeService.generatePng(anyString())).thenThrow(new IllegalStateException());
    assertBusinessError(
        TicketErrorCode.TICKET_GENERATION_FAILED.get(), () -> service.generateTickets(booking));
    verifyNoInteractions(ticketRepository);
  }

  @Test
  void invalidateMarksTicketsUsed() {
    Ticket ticket = Ticket.builder().isUsed(false).build();
    booking.setTickets(List.of(ticket));
    service.invalidateTickets(booking);
    assertThat(ticket.getIsUsed()).isTrue();
    assertThat(ticket.getUsedAt()).isNotNull();
    verify(ticketRepository).saveAll(List.of(ticket));
  }
}
