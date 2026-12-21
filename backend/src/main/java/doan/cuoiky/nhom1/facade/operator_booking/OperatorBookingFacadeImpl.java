package doan.cuoiky.nhom1.facade.operator_booking;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dtos.mapper.booking.OperatorBookingMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingListResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator_booking.OperatorBookingStatisticsDTO;
import doan.cuoiky.nhom1.dtos.reponse.pagination.PageableData;
import doan.cuoiky.nhom1.dtos.request.operator_booking.OperatorBookingSearchRequestDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.services.booking.OperatorBookingService;
import doan.cuoiky.nhom1.services.operator.OperatorService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class OperatorBookingFacadeImpl extends BaseFacade implements OperatorBookingFacade {

  private final OperatorBookingService operatorBookingService;
  private final OperatorService operatorService;

  private final OperatorBookingMapper operatorBookingMapper;

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<List<OperatorBookingListResponseDTO>> getOperatorBookings(
      OperatorBookingSearchRequestDTO requestDTO) {

    User user = getCurrentUser();
    Operator operator = operatorService.getOperatorByUserIdOrThrow(user.getId());

    // Get bookings
    Page<Booking> bookings =
        operatorBookingService.getOperatorBookings(operator.getId(), requestDTO);

    // Map to DTO
    List<OperatorBookingListResponseDTO> data =
        bookings.getContent().stream().map(operatorBookingMapper::toListResponseDTO).toList();

    PageableData pagingData =
        new PageableData(
            requestDTO.getPage() - 1,
            requestDTO.getSize(),
            bookings.getTotalPages(),
            bookings.getTotalElements());

    return BaseResponse.<List<OperatorBookingListResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message("Get operator bookings successfully")
        .pagination(pagingData)
        .data(data)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<OperatorBookingDetailResponseDTO> getOperatorBookingDetail(Long bookingId) {

    User user = getCurrentUser();
    Operator operator = operatorService.getOperatorByUserIdOrThrow(user.getId());

    // Get booking and validate access
    Booking booking = operatorBookingService.getOperatorBookingDetail(operator.getId(), bookingId);

    // Map to DTO
    OperatorBookingDetailResponseDTO data = operatorBookingMapper.toDetailResponseDTO(booking);

    return BaseResponse.<OperatorBookingDetailResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Get booking detail successfully")
        .data(data)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<List<OperatorBookingListResponseDTO>> getBookingsByTrip(Long tripId) {

    User user = getCurrentUser();
    Operator operator = operatorService.getOperatorByUserIdOrThrow(user.getId());

    // Get bookings for specific trip
    List<Booking> bookings =
        operatorBookingService.getOperatorBookingsByTrip(operator.getId(), tripId);

    // Map to DTO
    List<OperatorBookingListResponseDTO> data =
        bookings.stream().map(operatorBookingMapper::toListResponseDTO).toList();

    return BaseResponse.<List<OperatorBookingListResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message("Get trip bookings successfully")
        .data(data)
        .build();
  }

  @Override
  @Transactional(readOnly = true)
  public BaseResponse<OperatorBookingStatisticsDTO> getBookingStatistics(
      Instant fromDate, Instant toDate) {

    User user = getCurrentUser();
    Operator operator = operatorService.getOperatorByUserIdOrThrow(user.getId());

    // Set default date range if not provided
    if (fromDate == null) {
      fromDate = Instant.now().minus(java.time.Duration.ofDays(30));
    }
    if (toDate == null) {
      toDate = Instant.now();
    }

    // Get statistics from repository
    Object[] stats =
        operatorBookingService.getOperatorBookingStatistics(operator.getId(), fromDate, toDate);

    // Parse statistics
    OperatorBookingStatisticsDTO data = parseStatistics(stats);

    return BaseResponse.<OperatorBookingStatisticsDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Get booking statistics successfully")
        .data(data)
        .build();
  }

  private OperatorBookingStatisticsDTO parseStatistics(Object[] stats) {
    if (stats == null || stats.length == 0) {
      return OperatorBookingStatisticsDTO.builder()
          .totalBookings(0L)
          .confirmedBookings(0L)
          .pendingBookings(0L)
          .cancelledBookings(0L)
          .totalRevenue(BigDecimal.ZERO)
          .build();
    }

    return OperatorBookingStatisticsDTO.builder()
        .totalBookings((Long) stats[0])
        .confirmedBookings((Long) stats[1])
        .pendingBookings((Long) stats[2])
        .cancelledBookings((Long) stats[3])
        .totalRevenue((BigDecimal) stats[4])
        .build();
  }
}
