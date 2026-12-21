package doan.cuoiky.nhom1.services.seat;

import static doan.cuoiky.nhom1.support.TestFixtures.assertBusinessError;
import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.seat;
import static doan.cuoiky.nhom1.support.TestFixtures.trip;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.SeatInstanceRepository;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.dtos.websocket.SeatUpdateBatchMessage;
import doan.cuoiky.nhom1.services.websocket.WebSocketService;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.error.booking.SeatErrorCode;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.TypedQuery;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;

class SeatInstanceServiceTest extends MockitoTestBase {
  private static final List<String> NUMBERS = List.of("A1", "A2");

  @Mock SeatInstanceRepository seatRepository;
  @Mock TripRepository tripRepository;
  @Mock EntityManager entityManager;
  @Mock WebSocketService webSocketService;
  @Mock TypedQuery<SeatInstance> query;
  @InjectMocks SeatInstanceService service;

  private final User me = user(1, "me@test.vn");
  private final User other = user(2, "other@test.vn");
  private final Trip trip = trip(5, inHours(10));
  private final SeatInstance a1 = seat("A1", SeatInstancesStatus.AVAILABLE, "200000");
  private final SeatInstance a2 = seat("A2", SeatInstancesStatus.AVAILABLE, "200000");

  @BeforeEach
  void setUp() {
    lenient()
        .when(entityManager.createQuery(anyString(), eq(SeatInstance.class)))
        .thenReturn(query);
    lenient().when(query.setParameter(anyString(), any())).thenReturn(query);
    lenient().when(query.setLockMode(any())).thenReturn(query);
    lenient().when(query.getResultList()).thenReturn(List.of(a1, a2));
    lenient().when(tripRepository.findById(5L)).thenReturn(Optional.of(trip));
  }

  @Test
  void holdLocksSeatsForFifteenMinutes() {
    var response = service.holdSeats(5L, NUMBERS, me);

    assertThat(response.getSeats()).isEqualTo(NUMBERS);
    assertThat(response.getExpiresInSeconds()).isEqualTo(900);
    assertThat(response.getHeldUntil())
        .isCloseTo(Instant.now().plusSeconds(900), within(30, ChronoUnit.SECONDS));
    assertThat(List.of(a1, a2))
        .allMatch(s -> s.getStatus() == SeatInstancesStatus.HELD && s.getUser() == me);
    assertThat(trip.getAvailableSeats()).isEqualTo(8);
    verify(query).setLockMode(LockModeType.PESSIMISTIC_WRITE);
  }

  @Test
  void holdBroadcastsToOtherUsers() {
    service.holdSeats(5L, NUMBERS, me);
    ArgumentCaptor<SeatUpdateBatchMessage> message =
        ArgumentCaptor.forClass(SeatUpdateBatchMessage.class);
    verify(webSocketService).broadcastSeatBatchUpdate(eq(5L), message.capture());
    assertThat(message.getValue().getAction()).isEqualTo("HOLD");
    assertThat(message.getValue().getSeats()).extracting("seatNumber").containsExactly("A1", "A2");
  }

  @Test
  void holdFailsWhenASeatDoesNotExist() {
    when(query.getResultList()).thenReturn(List.of(a1));
    assertBusinessError(
        SeatErrorCode.SEAT_NOT_HELD.get(), () -> service.holdSeats(5L, NUMBERS, me));
  }

  @ParameterizedTest
  @EnumSource(
      value = SeatInstancesStatus.class,
      names = {"BOOKED", "DISABLED"})
  void holdFailsWhenSeatIsTaken(SeatInstancesStatus status) {
    a2.setStatus(status);
    assertBusinessError(
        SeatErrorCode.SEAT_NOT_AVAILABLE.get(), () -> service.holdSeats(5L, NUMBERS, me));
    assertThat(a1.getStatus()).isEqualTo(SeatInstancesStatus.AVAILABLE);
    verifyNoInteractions(webSocketService);
  }

  @Test
  void holdFailsWhenSeatIsHeldByAnotherUser() {
    heldBy(other);
    a1.setHeldUntil(inHours(1));
    a2.setHeldUntil(inHours(1));
    assertBusinessError(
        SeatErrorCode.SEAT_NOT_AVAILABLE.get(), () -> service.holdSeats(5L, NUMBERS, me));
    assertThat(a1.getUser()).isSameAs(other);
  }

  @Test
  void holdingOwnSeatsAgainExtendsTimeWithoutCountingTwice() {
    heldBy(me);
    Booking pending = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
    a1.setBooking(pending);
    a1.setHeldUntil(inHours(-1));
    a2.setHeldUntil(inHours(1));
    service.holdSeats(5L, NUMBERS, me);
    assertThat(a1.getHeldUntil()).isAfter(Instant.now());
    assertThat(a1.getBooking()).isSameAs(pending);
    assertThat(trip.getAvailableSeats()).isEqualTo(10);
  }

  @Test
  void expiredHoldCanBeTakenOverAndForgetsOldBooking() {
    heldBy(other);
    a1.setHeldUntil(inHours(-1));
    a1.setBooking(booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID));
    a2.setStatus(SeatInstancesStatus.AVAILABLE);
    a2.setUser(null);
    service.holdSeats(5L, NUMBERS, me);
    assertThat(a1.getUser()).isSameAs(me);
    assertThat(a1.getBooking()).isNull();
    assertThat(trip.getAvailableSeats()).isEqualTo(9);
  }

  @Test
  void seatAlreadyReturnedBySchedulerIsNotCountedTwice() {
    a1.setTrip(trip);
    when(seatRepository.findByBookingIdForUpdate(1L)).thenReturn(List.of(a1));
    service.releaseSeats(booking(1, BookingStatus.CANCELLED, TransactionStatus.UNPAID));
    assertThat(trip.getAvailableSeats()).isEqualTo(10);
  }

  @Test
  void bookingWithoutSeatsCannotBeConfirmed() {
    Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
    assertThatThrownBy(() -> service.bookSeats(booking)).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void releaseReturnsSeatsToTrip() {
    heldBy(me);
    service.releaseSeatsHeldByUser(5L, NUMBERS, me);
    assertThat(List.of(a1, a2))
        .allMatch(
            s ->
                s.getStatus() == SeatInstancesStatus.AVAILABLE
                    && s.getUser() == null
                    && s.getHeldUntil() == null);
    assertThat(trip.getAvailableSeats()).isEqualTo(12);
  }

  @Test
  void releaseRejectsInvalidSeats() {
    assertBusinessError(
        SeatErrorCode.SEAT_NOT_HELD.get(), () -> service.releaseSeatsHeldByUser(5L, NUMBERS, me));
    heldBy(other);
    assertBusinessError(
        SeatErrorCode.SEAT_NOT_HELD_BY_YOU.get(),
        () -> service.releaseSeatsHeldByUser(5L, NUMBERS, me));
    when(query.getResultList()).thenReturn(List.of());
    assertBusinessError(
        SeatErrorCode.SEAT_NOT_FOUND.get(), () -> service.releaseSeatsHeldByUser(5L, NUMBERS, me));
  }

  @Test
  void getSeatsHeldByUser() {
    when(seatRepository.findByTripIdAndSeatNumberIn(5L, NUMBERS)).thenReturn(List.of(a1, a2));
    assertBusinessError(
        SeatErrorCode.SEAT_NOT_HELD.get(), () -> service.getSeatsHeldByUser(5L, NUMBERS, me));
    heldBy(other);
    assertBusinessError(
        SeatErrorCode.SEAT_NOT_HELD.get(), () -> service.getSeatsHeldByUser(5L, NUMBERS, me));
    heldBy(me);
    assertThat(service.getSeatsHeldByUser(5L, NUMBERS, me)).containsExactly(a1, a2);

    when(seatRepository.findByTripIdAndSeatNumberIn(5L, NUMBERS)).thenReturn(List.of(a1));
    assertBusinessError(
        SeatErrorCode.SEAT_NOT_HELD.get(), () -> service.getSeatsHeldByUser(5L, NUMBERS, me));
  }

  @Test
  void assignBookBookedSeats() {
    Booking booking = booking(1, BookingStatus.PENDING, TransactionStatus.UNPAID);
    service.assignSeatsToBooking(List.of(a1, a2), booking);
    assertThat(a1.getBooking()).isSameAs(booking);

    heldBy(me);
    when(seatRepository.findByBookingIdForUpdate(1L)).thenReturn(List.of(a1, a2));
    service.bookSeats(booking);
    assertThat(List.of(a1, a2)).allMatch(s -> s.getStatus() == SeatInstancesStatus.BOOKED);
    assertThatThrownBy(() -> service.bookSeats(booking)).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void releaseSeatsOfBooking() {
    Booking booking = booking(1, BookingStatus.CANCELLED, TransactionStatus.PAID);
    a1.setStatus(SeatInstancesStatus.BOOKED);
    a1.setBooking(booking);
    a1.setTrip(trip);
    when(seatRepository.findByBookingIdForUpdate(1L)).thenReturn(List.of(a1));
    service.releaseSeats(booking);
    assertThat(a1.getStatus()).isEqualTo(SeatInstancesStatus.AVAILABLE);
    assertThat(a1.getBooking()).isNull();
  }

  @Test
  void releaseSeatsOfBookingRestoresAvailableCount() {
    trip.setAvailableSeats(9);
    Booking booking = booking(1, BookingStatus.CANCELLED, TransactionStatus.PAID);
    booking.setTrip(trip);
    a1.setStatus(SeatInstancesStatus.BOOKED);
    a1.setTrip(trip);
    when(seatRepository.findByBookingIdForUpdate(1L)).thenReturn(List.of(a1));
    service.releaseSeats(booking);
    assertThat(trip.getAvailableSeats()).isEqualTo(10);
  }

  private void heldBy(User holder) {
    for (SeatInstance seat : List.of(a1, a2)) {
      seat.setStatus(SeatInstancesStatus.HELD);
      seat.setUser(holder);
    }
  }
}
