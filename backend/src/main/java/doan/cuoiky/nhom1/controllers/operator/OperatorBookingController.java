package doan.cuoiky.nhom1.controllers.operator;

import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingListResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingStatisticsDTO;
import doan.cuoiky.nhom1.dtos.request.operator_booking.OperatorBookingSearchRequestDTO;
import doan.cuoiky.nhom1.facade.operator_booking.OperatorBookingFacade;
import doan.cuoiky.nhom1.shared.annotation.ApiOrder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@PreAuthorize("hasRole('OPERATOR')")
@Slf4j
@RestController
@RequestMapping("/api/v1/operator/bookings")
@RequiredArgsConstructor
@Tag(
    name = "Operator - Booking Management",
    description = "APIs for operator to manage customer bookings")
public class OperatorBookingController {

  private final OperatorBookingFacade operatorBookingFacade;

  @ApiOrder(value = 1)
  @GetMapping
  @Operation(summary = "Get all bookings for operator's trips with filters")
  public ResponseEntity<BaseResponse<List<OperatorBookingListResponseDTO>>> getOperatorBookings(
      @ModelAttribute OperatorBookingSearchRequestDTO request) {

    BaseResponse<List<OperatorBookingListResponseDTO>> response =
        operatorBookingFacade.getOperatorBookings(request);

    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 2)
  @GetMapping("/{bookingId}")
  @Operation(summary = "Get booking detail")
  public ResponseEntity<BaseResponse<OperatorBookingDetailResponseDTO>> getBookingDetail(
      @PathVariable Long bookingId) {
    BaseResponse<OperatorBookingDetailResponseDTO> response =
        operatorBookingFacade.getOperatorBookingDetail(bookingId);

    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 3)
  @GetMapping("/trip/{tripId}")
  @Operation(summary = "Get all bookings for a specific trip")
  public ResponseEntity<BaseResponse<List<OperatorBookingListResponseDTO>>> getBookingsByTrip(
      @PathVariable Long tripId) {
    BaseResponse<List<OperatorBookingListResponseDTO>> response =
        operatorBookingFacade.getBookingsByTrip(tripId);

    return ResponseEntity.ok(response);
  }

  @ApiOrder(value = 4)
  @GetMapping("/statistics")
  @Operation(summary = "Get booking statistics for dashboard")
  public ResponseEntity<BaseResponse<OperatorBookingStatisticsDTO>> getBookingStatistics(
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          Instant fromDate,
      @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
          Instant toDate) {
    BaseResponse<OperatorBookingStatisticsDTO> response =
        operatorBookingFacade.getBookingStatistics(fromDate, toDate);

    return ResponseEntity.ok(response);
  }
}
