package doan.cuoiky.nhom1.facade.booking_ticket;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.promotion;
import static doan.cuoiky.nhom1.support.TestFixtures.seat;
import static doan.cuoiky.nhom1.support.TestFixtures.trip;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.HoldSeatsResponseDTO;
import doan.cuoiky.nhom1.dtos.request.booking_ticket.CreateBookingRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripSearchRequestDTO;
import doan.cuoiky.nhom1.dtos.websocket.SeatUpdateBatchMessage;
import doan.cuoiky.nhom1.services.booking.BookingService;
import doan.cuoiky.nhom1.services.promotion.PromotionService;
import doan.cuoiky.nhom1.services.route.RouteService;
import doan.cuoiky.nhom1.services.seat.SeatInstanceService;
import doan.cuoiky.nhom1.services.trip.TripService;
import doan.cuoiky.nhom1.services.websocket.WebSocketService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.trip.DropoffPointErrorCode;
import doan.cuoiky.nhom1.shared.error.trip.PickupPointErrorCode;
import doan.cuoiky.nhom1.shared.exception.BusinessException;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.PromotionValidator;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;

class BookingTicketFacadeImplTest extends MockitoTestBase {
  private static final List<String> NUMBERS = List.of("A1", "A2");

  @Mock UserRepository userRepository;
  @Mock BookingService bookingService;
  @Mock SeatInstanceService seatInstanceService;
  @Mock RouteService routeService;
  @Mock TripService tripService;
  @Mock PickupPointRepository pickupPointRepository;
  @Mock DropoffPointRepository dropoffPointRepository;
  @Mock PromotionService promotionService;
  @Mock PromotionValidator promotionValidator;
  @Mock WebSocketService webSocketService;
  @Spy BookingMapper bookingMapper = Mappers.getMapper(BookingMapper.class);
  @InjectMocks BookingTicketFacadeImpl facade;

  private final User user = user(1, "a@test.vn", "CLIENT");
  private CreateBookingRequestDTO request;

  @BeforeEach
  void setUp() {
    loginAs(facade, userRepository, user);
    Trip trip = trip(5, inHours(24));
    SeatInstance a1 = seat("A1", SeatInstancesStatus.HELD, "200000");
    SeatInstance a2 = seat("A2", SeatInstancesStatus.HELD, "300000");
    a1.setTrip(trip);
    a2.setTrip(trip);
    lenient()
        .when(seatInstanceService.getSeatsHeldByUser(5L, NUMBERS, user))
        .thenReturn(List.of(a1, a2));
    lenient().when(pickupPointRepository.findById(1L)).thenReturn(Optional.of(new PickupPoint()));
    lenient().when(dropoffPointRepository.findById(2L)).thenReturn(Optional.of(new DropoffPoint()));
    request =
        CreateBookingRequestDTO.builder()
            .tripId(5L)
            .seatNumbers(NUMBERS)
            .pickupPointId(1L)
            .dropoffPointId(2L)
            .passengerName("An")
            .passengerPhone("0900000001")
            .passengerEmail("an@test.vn")
            .build();
  }

  @Test
  void createBookingWithoutPromotion() {
    var data = facade.createBooking(request).getData();

    assertThat(data.getSubtotal()).isEqualByComparingTo("500000");
    assertThat(data.getDiscount()).isEqualByComparingTo("0");
    assertThat(data.getTotal()).isEqualByComparingTo("500000");
    assertThat(data.getSeatNumbers()).isEqualTo(NUMBERS);
    Booking booking = savedBooking();
    assertThat(booking.getBookingCode()).matches("BKG-[0-9A-F]{8}");
    assertThat(booking.getStatus()).isEqualTo(BookingStatus.PENDING);
    assertThat(booking.getPaymentStatus()).isEqualTo(TransactionStatus.UNPAID);
    assertThat(booking.getUser()).isSameAs(user);
    assertThat(booking.getExpiresAt())
        .isCloseTo(Instant.now().plusSeconds(900), within(30, ChronoUnit.SECONDS));
    verify(seatInstanceService).assignSeatsToBooking(anyList(), same(booking));
    verifyNoInteractions(promotionService, promotionValidator);
    assertThat(broadcastAction()).isEqualTo("BOOK");
  }

  @Test
  void createBookingWithPromotion() {
    request.setPromotionCode("SALE10");
    Promotion promo = promotion();
    when(promotionValidator.validatePromotionCode("SALE10", user, 10L, 20L)).thenReturn(promo);
    when(promotionService.calculateDiscount(eq(promo), any())).thenReturn(new BigDecimal("50000"));

    var data = facade.createBooking(request).getData();

    assertThat(data.getDiscount()).isEqualByComparingTo("50000");
    assertThat(data.getTotal()).isEqualByComparingTo("450000");
    Booking booking = savedBooking();
    verify(promotionService).applyPromotionToBooking(booking, "SALE10");
  }

  @Test
  void blankPromotionCodeIsIgnored() {
    request.setPromotionCode("");
    facade.createBooking(request);
    verify(promotionService, never()).applyPromotionToBooking(any(), any());
  }

  @Test
  void unknownPickupOrDropoffPoint() {
    request.setDropoffPointId(9L);
    assertBusinessError(
        DropoffPointErrorCode.DROP_OFF_POINT_NOT_FOUND.get(), () -> facade.createBooking(request));
    request.setPickupPointId(9L);
    assertBusinessError(
        PickupPointErrorCode.PICKUP_NOT_FOUND.get(), () -> facade.createBooking(request));
    verifyNoInteractions(bookingService);
  }

  @Test
  void holdSeats() {
    HoldSeatsResponseDTO held = new HoldSeatsResponseDTO();
    when(seatInstanceService.holdSeats(5L, NUMBERS, user)).thenReturn(held);
    assertThat(facade.holdSeats(5L, NUMBERS).getData()).isSameAs(held);
  }

  @Test
  void releaseSeats() {
    assertThat(facade.releaseSeatsHeldByUser(5L, NUMBERS).getData())
        .isEqualTo("Released 2 seat(s)");
    verify(seatInstanceService).releaseSeatsHeldByUser(5L, NUMBERS, user);
    assertThat(broadcastAction()).isEqualTo("RELEASE");
  }

  @Test
  void cancelReleasesSeats() {
    Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
    booking.setUser(user);
    when(bookingService.getBookingOrThrow(1L)).thenReturn(booking);
    assertThat(facade.cancelBooking(1L).getStatus()).isEqualTo(200);
    verify(seatInstanceService).releaseSeats(booking);
    verify(bookingService).cancel(booking);
  }

  @Test
  void cannotCancelBookingOfAnotherUser() {
    Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
    booking.setUser(user(2, "khac@test.vn", "CLIENT"));
    when(bookingService.getBookingOrThrow(1L)).thenReturn(booking);
    assertThatThrownBy(() -> facade.cancelBooking(1L)).isInstanceOf(BusinessException.class);
    verify(bookingService, never()).cancel(any());
  }

  @Test
  void lookupsAreDelegated() {
    TripSearchRequestDTO search = new TripSearchRequestDTO();
    facade.getFromProvince("a");
    facade.getToProvince("b");
    facade.searchTrips(search);
    facade.getSeatLayoutByTripId(5L);
    facade.getPickupPointsByTrip(5L);
    facade.getDropOffsByTrip(5L);
    verify(routeService).getsFromProvince("a");
    verify(routeService).getsToProvince("b");
    verify(tripService).searchTrips(search);
    verify(tripService).getSeatLayoutByTripId(5L);
    verify(tripService).getPickupPointsByTrip(5L);
    verify(tripService).getDropOffsByTrip(5L);
  }

  private Booking savedBooking() {
    ArgumentCaptor<Booking> saved = ArgumentCaptor.forClass(Booking.class);
    verify(bookingService).saveBooking(saved.capture());
    return saved.getValue();
  }

  private String broadcastAction() {
    ArgumentCaptor<SeatUpdateBatchMessage> message =
        ArgumentCaptor.forClass(SeatUpdateBatchMessage.class);
    verify(webSocketService).broadcastSeatBatchUpdate(eq(5L), message.capture());
    assertThat(message.getValue().getSeats()).extracting("seatNumber").isEqualTo(NUMBERS);
    return message.getValue().getAction();
  }
}
