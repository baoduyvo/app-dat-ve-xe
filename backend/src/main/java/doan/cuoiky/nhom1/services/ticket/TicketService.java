package doan.cuoiky.nhom1.services.ticket;

import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Ticket;
import doan.cuoiky.nhom1.dao.repositories.SeatInstanceRepository;
import doan.cuoiky.nhom1.dao.repositories.TicketRepository;
import doan.cuoiky.nhom1.services.common.storage.CloudinaryService;
import doan.cuoiky.nhom1.services.system.QrCodeService;
import doan.cuoiky.nhom1.shared.error.booking.TicketErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import java.io.ByteArrayInputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketService {

  private final TicketRepository ticketRepo;
  private final SeatInstanceRepository seatRepo;

  private final CloudinaryService cloudinaryService;
  private final QrCodeService qrCodeService;

  @Transactional
  public void generateTickets(Booking booking) {

    List<SeatInstance> seats = seatRepo.findByBookingId(booking.getId());
    if (seats.isEmpty()) {
      throw new IllegalStateException("No seats found for booking " + booking.getId());
    }

    List<Ticket> tickets = new ArrayList<>();

    for (SeatInstance seat : seats) {

      String ticketCode = UUID.randomUUID().toString();
      String qrData = buildQrPayload(booking, seat, ticketCode);
      String objectName = "tickets/" + ticketCode;

      try {
        byte[] qrImage = qrCodeService.generatePng(qrData);
        String qrUrl =
            cloudinaryService.uploadFile(
                "tickets", objectName, new ByteArrayInputStream(qrImage), "image/png");

        Ticket ticket =
            Ticket.builder()
                .booking(booking)
                .seatNumber(seat.getSeatNumber())
                .ticketCode(ticketCode)
                .qrCodeData(qrData)
                .qrCodeImageUrl(qrUrl)
                .passengerName(booking.getPassengerName())
                .passengerPhone(booking.getPassengerPhone())
                .issuedAt(Instant.now())
                .isUsed(false)
                .build();

        tickets.add(ticket);
      } catch (Exception e) {
        log.error("Error generating ticket for booking " + booking.getId(), e);
        throw new BusinessException(TicketErrorCode.TICKET_GENERATION_FAILED.get());
      }
    }

    ticketRepo.saveAll(tickets);
  }

  private String buildQrPayload(Booking booking, SeatInstance seat, String ticketCode) {
    return String.format(
        "ticketCode=%s|bookingId=%s|seat=%s|route=%s|departure=%s",
        ticketCode,
        booking.getId(),
        seat.getSeatNumber(),
        booking.getTrip().getRoute().getName(),
        booking.getTrip().getDepartureTime());
  }

  @Transactional
  public void invalidateTickets(Booking booking) {
    List<Ticket> tickets = booking.getTickets();

    Instant now = Instant.now();
    for (Ticket ticket : tickets) {
      ticket.setIsUsed(true);
      ticket.setUsedAt(now);
    }

    ticketRepo.saveAll(tickets);
  }
}
