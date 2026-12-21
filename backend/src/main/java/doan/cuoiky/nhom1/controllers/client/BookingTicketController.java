package doan.cuoiky.nhom1.controllers.client;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.BookingResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.HoldSeatsResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.SearchLocationResponse;
import doan.cuoiky.nhom1.dtos.reponse.points.PointResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripResponseDTO;
import doan.cuoiky.nhom1.dtos.request.booking_ticket.CreateBookingRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripSearchRequestDTO;
import doan.cuoiky.nhom1.facade.booking_ticket.BookingTicketFacade;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/booking-ticket")
@RequiredArgsConstructor
@Tag(name = "Client - Booking Ticket Management", description = "APIs for booking ticket flow")
public class BookingTicketController {

  private final BookingTicketFacade bookingTicketFacade;

  @ApiOrder(value = 1)
  @Operation(
      summary = "Get from provinces",
      description = "Get list of from provinces from routes (searchable)")
  @GetMapping("/from-provinces")
  public ResponseEntity<BaseResponse<List<SearchLocationResponse>>> getsFromProvince(
      @RequestParam(required = false) String keyword) {

    var response = bookingTicketFacade.getFromProvince(keyword);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 2)
  @Operation(
      summary = "Get to provinces",
      description = "Get list of to provinces from routes (searchable)")
  @GetMapping("/to-provinces")
  public ResponseEntity<BaseResponse<List<SearchLocationResponse>>> getsToProvince(
      @RequestParam(required = false) String keyword) {

    var response = bookingTicketFacade.getToProvince(keyword);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 3)
  @Operation(
      summary = "Search trips",
      description = "Search trips by fromProvince, toProvince and departure date range")
  @PostMapping(value = "trips/search", consumes = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<BaseResponse<List<TripResponseDTO.TripProjectionResponse>>> searchTrips(
      @Valid @RequestBody TripSearchRequestDTO request) {

    var response = bookingTicketFacade.searchTrips(request);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 3)
  @Operation(
      summary = "Get seat by trip",
      description = "Return seat (grouped by floor) for mobile")
  @GetMapping("trips/{tripId}/seats")
  public ResponseEntity<BaseResponse<SeatLayoutResponseDTO>> getSeatsByTripId(
      @Parameter(description = "Trip ID", example = "1", required = true) @PathVariable
          Long tripId) {

    var response = bookingTicketFacade.getSeatLayoutByTripId(tripId);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 4)
  @PostMapping("/hold-seats")
  public ResponseEntity<BaseResponse<HoldSeatsResponseDTO>> holdSeats(
      @RequestParam Long tripId, @RequestParam List<String> seatNumbers) {

    BaseResponse<HoldSeatsResponseDTO> response =
        bookingTicketFacade.holdSeats(tripId, seatNumbers);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 5)
  @Operation(
      summary = "Release held seats",
      description = "User can manually release their held seats before expiry")
  @PostMapping("/release-seats")
  public ResponseEntity<BaseResponse<String>> releaseSeatsHeldByUser(
      @RequestParam Long tripId, @RequestParam List<String> seatNumbers) {
    BaseResponse<String> response = bookingTicketFacade.releaseSeatsHeldByUser(tripId, seatNumbers);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 6)
  @Operation(
      summary = "Get pickup point by trip",
      description = "Return pickup point (grouped by floor) for mobile")
  @GetMapping("trips/{tripId}/pick-ups")
  public ResponseEntity<BaseResponse<List<PointResponseDTO>>> getPickupPointsByTripId(
      @Parameter(description = "Trip ID", example = "1", required = true) @PathVariable
          Long tripId) {

    var response = bookingTicketFacade.getPickupPointsByTrip(tripId);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 7)
  @GetMapping("trips/{tripId}/drop-offs")
  public ResponseEntity<BaseResponse<List<PointResponseDTO>>> getDropOffsByTripId(
      @Parameter(description = "Trip ID", example = "1", required = true) @PathVariable
          Long tripId) {

    var response = bookingTicketFacade.getDropOffsByTrip(tripId);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 8)
  @PostMapping("/create")
  public ResponseEntity<BaseResponse<BookingResponseDTO>> createBooking(
      @Valid @RequestBody CreateBookingRequestDTO request) {

    BaseResponse<BookingResponseDTO> response = bookingTicketFacade.createBooking(request);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 9)
  @PostMapping("/{id}/cancel")
  public ResponseEntity<BaseResponse<String>> cancelBooking(@PathVariable Long id) {
    return ResponseEntity.ok(bookingTicketFacade.cancelBooking(id));
  }
}
