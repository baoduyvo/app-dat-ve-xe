package doan.cuoiky.nhom1.controllers.client;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.CancelMyBookingResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.CancellationFeeResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.my_booking.MyBookingResponseDTO;
import doan.cuoiky.nhom1.dtos.request.my_booking.CancelMyBookingRequestDTO;
import doan.cuoiky.nhom1.dtos.request.my_booking.MyBookingFilterRequestDTO;
import doan.cuoiky.nhom1.facade.my_booking.MyBookingFacade;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import doan.cuoiky.nhom1.shared.util.ClientIpUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/client/my-bookings")
@RequiredArgsConstructor
@Tag(name = "Client - My Bookings", description = "My Bookings API")
public class MyBookingController {

  private final MyBookingFacade myBookingFacade;

  @ApiOrder(value = 1)
  @Operation(
      summary = "Get my bookings with filters",
      description = "Get all bookings of current user with optional filters")
  @PostMapping
  public ResponseEntity<BaseResponse<List<MyBookingResponseDTO>>> getMyBookings(
      @Valid @RequestBody MyBookingFilterRequestDTO request) {

    var response = myBookingFacade.getMyBookings(request);
    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 2)
  @GetMapping("/{bookingId}")
  @Operation(summary = "Get booking detail with all tickets")
  public ResponseEntity<BaseResponse<MyBookingResponseDTO>> getMyBookingDetail(
      @PathVariable Long bookingId) {

    BaseResponse<MyBookingResponseDTO> response = myBookingFacade.getMyBookingDetail(bookingId);

    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 3)
  @PostMapping("/{bookingId}/cancel")
  @Operation(summary = "Cancel entire booking and request refund")
  public ResponseEntity<BaseResponse<CancelMyBookingResponseDTO>> cancelMyBooking(
      HttpServletRequest request,
      @PathVariable Long bookingId,
      @Valid @RequestBody CancelMyBookingRequestDTO requestDTO) {

    String clientIp = ClientIpUtils.getClientIp(request);

    BaseResponse<CancelMyBookingResponseDTO> response =
        myBookingFacade.cancelMyBooking(
            bookingId, requestDTO.getReason(), requestDTO.getDescription(), clientIp);

    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 4)
  @GetMapping("/{bookingId}/cancellation-fee")
  @Operation(summary = "Calculate cancellation fee for booking")
  public ResponseEntity<BaseResponse<CancellationFeeResponseDTO>> calculateCancellationFee(
      @PathVariable Long bookingId) {

    BaseResponse<CancellationFeeResponseDTO> response =
        myBookingFacade.calculateCancellationFee(bookingId);

    return ResponseEntity.ok(response);
  }
}
