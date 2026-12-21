package doan.cuoiky.nhom1.facade.operator_booking;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingListResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingStatisticsDTO;
import doan.cuoiky.nhom1.dtos.request.operator_booking.OperatorBookingSearchRequestDTO;
import java.time.Instant;
import java.util.List;

public interface OperatorBookingFacade {

  BaseResponse<List<OperatorBookingListResponseDTO>> getOperatorBookings(
      OperatorBookingSearchRequestDTO filterDTO);

  BaseResponse<OperatorBookingDetailResponseDTO> getOperatorBookingDetail(Long bookingId);

  BaseResponse<List<OperatorBookingListResponseDTO>> getBookingsByTrip(Long tripId);

  BaseResponse<OperatorBookingStatisticsDTO> getBookingStatistics(Instant fromDate, Instant toDate);
}
