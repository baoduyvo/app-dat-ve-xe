package doan.cuoiky.nhom1.facade.my_booking;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.CancelMyBookingResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.CancellationFeeResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.MyBookingResponseDTO;
import doan.cuoiky.nhom1.dtos.request.my_booking.MyBookingFilterRequestDTO;
import java.util.List;

public interface MyBookingFacade {

  BaseResponse<List<MyBookingResponseDTO>> getMyBookings(MyBookingFilterRequestDTO requestDTO);

  BaseResponse<MyBookingResponseDTO> getMyBookingDetail(Long bookingId);

  BaseResponse<CancelMyBookingResponseDTO> cancelMyBooking(
      Long bookingId, String reason, String description, String clientIp);

  BaseResponse<CancellationFeeResponseDTO> calculateCancellationFee(Long bookingId);
}
