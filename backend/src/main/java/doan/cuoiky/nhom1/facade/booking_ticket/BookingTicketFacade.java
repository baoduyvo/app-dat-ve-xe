package doan.cuoiky.nhom1.facade.booking_ticket;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.BookingResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.HoldSeatsResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.SearchLocationResponse;
import doan.cuoiky.nhom1.dtos.reponse.points.PointResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripResponseDTO;
import doan.cuoiky.nhom1.dtos.request.booking_ticket.CreateBookingRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripSearchRequestDTO;
import java.util.List;

public interface BookingTicketFacade {

  BaseResponse<List<SearchLocationResponse>> getFromProvince(String keyword);

  BaseResponse<List<SearchLocationResponse>> getToProvince(String keyword);

  BaseResponse<List<TripResponseDTO.TripProjectionResponse>> searchTrips(
      TripSearchRequestDTO request);

  BaseResponse<SeatLayoutResponseDTO> getSeatLayoutByTripId(Long tripId);

  BaseResponse<List<PointResponseDTO>> getPickupPointsByTrip(Long tripId);

  BaseResponse<List<PointResponseDTO>> getDropOffsByTrip(Long tripId);

  BaseResponse<HoldSeatsResponseDTO> holdSeats(Long tripId, List<String> seatNumbers);

  BaseResponse<String> releaseSeatsHeldByUser(Long tripId, List<String> seatNumbers);

  BaseResponse<BookingResponseDTO> createBooking(CreateBookingRequestDTO request);

  BaseResponse<String> cancelBooking(Long bookingId);
}
