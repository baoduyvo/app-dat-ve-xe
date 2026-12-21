package doan.cuoiky.nhom1.dtos.mapper.booking;

import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Ticket;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.BookingResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.MyBookingResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.TicketItemDTO;
import java.util.List;
import java.util.stream.Collectors;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface BookingMapper {

  @Mapping(target = "bookingId", source = "booking.id")
  @Mapping(target = "bookingCode", source = "booking.bookingCode")
  @Mapping(
      target = "seatNumbers",
      expression = "java(seats.stream().map(SeatInstance::getSeatNumber).toList())")
  @Mapping(target = "subtotal", source = "booking.subtotal")
  @Mapping(target = "discount", source = "booking.discountAmount")
  @Mapping(target = "total", source = "booking.totalPrice")
  @Mapping(target = "expiresAt", source = "booking.expiresAt")
  BookingResponseDTO toBookingResponseDTO(Booking booking, List<SeatInstance> seats);

  @Mapping(source = "id", target = "bookingId")
  @Mapping(source = "status", target = "bookingStatus")
  @Mapping(source = "trip.operator.name", target = "operatorName")
  @Mapping(source = "trip.operator.logoUrl", target = "operatorLogoUrl")
  @Mapping(source = "trip.route.fromProvince", target = "fromProvince")
  @Mapping(source = "trip.route.toProvince", target = "toProvince")
  @Mapping(
      expression = "java(formatTime(booking.getTrip().getDepartureTime()))",
      target = "departureTime")
  @Mapping(
      expression = "java(formatDate(booking.getTrip().getDepartureTime()))",
      target = "departureDate")
  @Mapping(source = "trip.departureTime", target = "departureDateTime")
  @Mapping(source = "pickupPoint.locationName", target = "pickup.name")
  @Mapping(source = "pickupPoint.address", target = "pickup.address")
  @Mapping(source = "dropoffPoint.locationName", target = "dropoff.name")
  @Mapping(source = "dropoffPoint.address", target = "dropoff.address")
  @Mapping(expression = "java(formatSeats(booking))", target = "seats")
  @Mapping(source = "tickets", target = "tickets", qualifiedByName = "mapTickets")
  @Mapping(source = "passengerName", target = "passenger.name")
  @Mapping(source = "passengerEmail", target = "passenger.email")
  @Mapping(source = "passengerPhone", target = "passenger.phone")
  @Mapping(source = "reservedAt", target = "timestamps.reservedAt")
  @Mapping(source = "confirmedAt", target = "timestamps.confirmedAt")
  @Mapping(source = "cancelledAt", target = "timestamps.cancelledAt")
  MyBookingResponseDTO toMyBookingDto(Booking booking);

  @Named("mapTickets")
  default java.util.List<TicketItemDTO> mapTickets(java.util.List<Ticket> tickets) {
    if (tickets == null) return java.util.Collections.emptyList();

    return tickets.stream().map(this::ticketToDto).toList();
  }

  @Mapping(source = "id", target = "ticketId")
  @Mapping(source = "uuid", target = "ticketUuid")
  TicketItemDTO ticketToDto(Ticket ticket);

  default String formatTime(java.time.Instant instant) {
    if (instant == null) return null;
    return java.time.LocalDateTime.ofInstant(instant, java.time.ZoneId.systemDefault())
        .toLocalTime()
        .format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"));
  }

  default String formatDate(java.time.Instant instant) {
    if (instant == null) return null;
    return java.time.LocalDateTime.ofInstant(instant, java.time.ZoneId.systemDefault())
        .toLocalDate()
        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
  }

  default String formatSeats(Booking booking) {
    if (booking.getTickets() == null || booking.getTickets().isEmpty()) {
      return booking.getSeatNumbersJson() != null
          ? String.join(", ", booking.getSeatNumbersJson())
          : "";
    }

    return booking.getTickets().stream()
        .map(Ticket::getSeatNumber)
        .sorted()
        .collect(Collectors.joining(", "));
  }
}
