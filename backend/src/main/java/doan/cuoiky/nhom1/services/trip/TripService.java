package doan.cuoiky.nhom1.services.trip;

import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.points.PointResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.route.PopularTripResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripResponseDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripBulkCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripSearchRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripUpdateRequestDTO;
import java.util.List;

public interface TripService {
  Trip getTripOrThrow(Long tripId);

  BaseResponse<TripResponseDTO> create(TripCreateRequestDTO request);

  BaseResponse<List<TripResponseDTO>> bulkCreate(TripBulkCreateRequestDTO request);

  BaseResponse<TripResponseDTO> getById(Long id);

  BaseResponse<TripResponseDTO> update(Long id, TripUpdateRequestDTO request);

  BaseResponse<Void> delete(Long id);

  BaseResponse<List<TripResponseDTO.TripProjectionResponse>> searchTrips(
      TripSearchRequestDTO request);

  BaseResponse<SeatLayoutResponseDTO> getSeatLayoutByTripId(Long tripId);

  BaseResponse<List<PointResponseDTO>> getPickupPointsByTrip(Long tripId);

  BaseResponse<List<PointResponseDTO>> getDropOffsByTrip(Long tripId);

  BaseResponse<List<PopularTripResponseDTO>> getPopularRoutes(int limit);

  BaseResponse<List<PopularTripResponseDTO>> getFeaturedRoutes(int limit);
}
