package doan.cuoiky.nhom1.facade.booking_ticket;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import doan.cuoiky.nhom1.dao.repositories.DropoffPointRepository;
import doan.cuoiky.nhom1.dao.repositories.PickupPointRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.booking.BookingMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.BookingResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.HoldSeatsResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.SearchLocationResponse;
import doan.cuoiky.nhom1.dtos.reponse.points.PointResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripResponseDTO;
import doan.cuoiky.nhom1.dtos.request.booking_ticket.CreateBookingRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripSearchRequestDTO;
import doan.cuoiky.nhom1.dtos.websocket.SeatStatusUpdateMessage;
import doan.cuoiky.nhom1.dtos.websocket.SeatUpdateBatchMessage;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.services.booking.BookingService;
import doan.cuoiky.nhom1.services.promotion.PromotionService;
import doan.cuoiky.nhom1.services.route.RouteService;
import doan.cuoiky.nhom1.services.seat.SeatInstanceService;
import doan.cuoiky.nhom1.services.trip.TripService;
import doan.cuoiky.nhom1.services.websocket.WebSocketService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.BookingErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.DropoffPointErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.PickupPointErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.validator.PromotionValidator;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class BookingTicketFacadeImpl extends BaseFacade implements BookingTicketFacade {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final BookingService bookingService;
  private final SeatInstanceService seatInstanceService;
  private final RouteService routeService;
  private final TripService tripService;

  private final PickupPointRepository pickupPointRepo;
  private final DropoffPointRepository dropOffPointRepo;

  private final PromotionService promotionService;
  private final PromotionValidator promotionValidator;

  private final BookingMapper bookingMapper;
  private final WebSocketService webSocketService;

  @Override
  public BaseResponse<List<SearchLocationResponse>> getFromProvince(String keyword) {

    return routeService.getsFromProvince(keyword);
  }

  @Override
  public BaseResponse<List<SearchLocationResponse>> getToProvince(String keyword) {

    return routeService.getsToProvince(keyword);
  }

  @Override
  public BaseResponse<List<TripResponseDTO.TripProjectionResponse>> searchTrips(
      TripSearchRequestDTO request) {

    return tripService.searchTrips(request);
  }

  @Override
  public BaseResponse<SeatLayoutResponseDTO> getSeatLayoutByTripId(Long tripId) {

    return tripService.getSeatLayoutByTripId(tripId);
  }

  @Override
  public BaseResponse<List<PointResponseDTO>> getPickupPointsByTrip(Long tripId) {

    return tripService.getPickupPointsByTrip(tripId);
  }

  @Override
  public BaseResponse<List<PointResponseDTO>> getDropOffsByTrip(Long tripId) {

    return tripService.getDropOffsByTrip(tripId);
  }

  @Override
  @Transactional
  public BaseResponse<HoldSeatsResponseDTO> holdSeats(Long tripId, List<String> seatNumbers) {

    User user = getCurrentUser();

    HoldSeatsResponseDTO data = seatInstanceService.holdSeats(tripId, seatNumbers, user);

    return BaseResponse.<HoldSeatsResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Seats held successfully")
        .data(data)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<String> releaseSeatsHeldByUser(Long tripId, List<String> seatNumbers) {

    User user = getCurrentUser();

    // Release seats held by this user
    seatInstanceService.releaseSeatsHeldByUser(tripId, seatNumbers, user);

    // Broadcast real-time update
    broadcastSeatReleased(tripId, seatNumbers);

    return BaseResponse.<String>builder()
        .status(HttpStatus.OK.value())
        .message("Seats released successfully")
        .data("Released " + seatNumbers.size() + " seat(s)")
        .build();
  }

  // Broadcast seat released
  private void broadcastSeatReleased(Long tripId, List<String> seatNumbers) {

    List<SeatStatusUpdateMessage> seatUpdates =
        seatNumbers.stream()
            .map(
                seatNumber ->
                    SeatStatusUpdateMessage.builder()
                        .tripId(tripId)
                        .seatNumber(seatNumber)
                        .status("AVAILABLE")
                        .heldByEmail(null)
                        .heldUntil(null)
                        .messageType("SEAT_RELEASED")
                        .build())
            .toList();

    SeatUpdateBatchMessage batchMessage =
        SeatUpdateBatchMessage.builder()
            .tripId(tripId)
            .seats(seatUpdates)
            .action("RELEASE")
            .build();

    webSocketService.broadcastSeatBatchUpdate(tripId, batchMessage);
  }

  @Override
  @Transactional
  public BaseResponse<BookingResponseDTO> createBooking(CreateBookingRequestDTO request) {

    User user = getCurrentUser();

    // Lấy ghế và validate vẫn HELD bởi user
    List<SeatInstance> seats =
        seatInstanceService.getSeatsHeldByUser(request.getTripId(), request.getSeatNumbers(), user);

    // Calculate subtotal & total
    BigDecimal subtotal =
        seats.stream().map(SeatInstance::getPrice).reduce(BigDecimal.ZERO, BigDecimal::add);

    // Validate promotion
    BigDecimal discount = BigDecimal.ZERO;
    if (request.getPromotionCode() != null && !request.getPromotionCode().isBlank()) {
      Trip trip = seats.get(0).getTrip();
      Promotion promo =
          promotionValidator.validatePromotionCode(
              request.getPromotionCode(),
              user,
              trip.getRoute().getId(),
              trip.getOperator().getId());
      discount = promotionService.calculateDiscount(promo, subtotal);
    }

    // Total price
    BigDecimal total = subtotal.subtract(discount);

    PickupPoint pickupPoint =
        pickupPointRepo
            .findById(request.getPickupPointId())
            .orElseThrow(() -> new BusinessException(PickupPointErrorCode.PICKUP_NOT_FOUND.get()));

    DropoffPoint dropoffPoint =
        dropOffPointRepo
            .findById(request.getDropoffPointId())
            .orElseThrow(
                () -> new BusinessException(DropoffPointErrorCode.DROP_OFF_POINT_NOT_FOUND.get()));

    // Create Booking
    Booking booking = new Booking();

    booking.setTrip(seats.get(0).getTrip());
    booking.setUser(user);
    booking.setPassengerName(request.getPassengerName());
    booking.setPassengerPhone(request.getPassengerPhone());
    booking.setPassengerEmail(request.getPassengerEmail());

    booking.setPickupPoint(pickupPoint);
    booking.setDropoffPoint(dropoffPoint);
    booking.setBookingCode(generateBookingCode());
    booking.setStatus(BookingStatus.PENDING);
    booking.setPaymentStatus(TransactionStatus.UNPAID);

    booking.setSubtotal(subtotal);
    booking.setDiscountAmount(discount);
    booking.setTotalPrice(total);
    booking.setExpiresAt(Instant.now().plusSeconds(15 * 60));

    booking.setSeatNumbersJson(seats.stream().map(SeatInstance::getSeatNumber).toList());

    bookingService.saveBooking(booking);

    // Update seat_instances.booking_id
    seatInstanceService.assignSeatsToBooking(seats, booking);

    // Insert booking_promotions
    if (request.getPromotionCode() != null && !request.getPromotionCode().isBlank()) {
      promotionService.applyPromotionToBooking(booking, request.getPromotionCode());
    }

    // Broadcast seat booked
    broadcastSeatBooked(request.getTripId(), request.getSeatNumbers());

    // Return booking info
    BookingResponseDTO responseDTO = bookingMapper.toBookingResponseDTO(booking, seats);

    return BaseResponse.<BookingResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message("Booking created successfully")
        .data(responseDTO)
        .build();
  }

  // Broadcast seat booked
  private void broadcastSeatBooked(Long tripId, List<String> seatNumbers) {

    List<SeatStatusUpdateMessage> seatUpdates =
        seatNumbers.stream()
            .map(
                seatNumber ->
                    SeatStatusUpdateMessage.builder()
                        .tripId(tripId)
                        .seatNumber(seatNumber)
                        .status("BOOKED")
                        .heldByEmail(null)
                        .heldUntil(null)
                        .messageType("SEAT_BOOKED")
                        .build())
            .toList();

    SeatUpdateBatchMessage batchMessage =
        SeatUpdateBatchMessage.builder().tripId(tripId).seats(seatUpdates).action("BOOK").build();

    webSocketService.broadcastSeatBatchUpdate(tripId, batchMessage);
  }

  @Override
  @Transactional
  public BaseResponse<String> cancelBooking(Long bookingId) {

    Booking booking = bookingService.getBookingOrThrow(bookingId);

    // Chỉ chủ vé mới được hủy
    if (!booking.getUser().getId().equals(getCurrentUser().getId())) {
      throw new BusinessException(BookingErrorCode.BOOKING_ACCESS_DENIED.get());
    }

    seatInstanceService.releaseSeats(booking);
    bookingService.cancel(booking);

    return BaseResponse.success("Booking cancelled successfully");
  }

  private String generateBookingCode() {
    return "BKG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
  }
}
