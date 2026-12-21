package doan.cuoiky.nhom1.dtos.mapper;

import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.operator;
import static doan.cuoiky.nhom1.support.TestFixtures.payment;
import static doan.cuoiky.nhom1.support.TestFixtures.refund;
import static doan.cuoiky.nhom1.support.TestFixtures.trip;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.entities.group6.Payment;
import doan.cuoiky.nhom1.dao.entities.group6.Refund;
import doan.cuoiky.nhom1.dao.entities.group6.Ticket;
import doan.cuoiky.nhom1.dao.entities.shared.Address;
import doan.cuoiky.nhom1.dtos.mapper.booking.BookingMapper;
import doan.cuoiky.nhom1.dtos.mapper.booking.OperatorBookingMapper;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorMapper;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorSettingMapper;
import doan.cuoiky.nhom1.dtos.mapper.points.DropOffPointMapper;
import doan.cuoiky.nhom1.dtos.mapper.points.PickupPointMapper;
import doan.cuoiky.nhom1.dtos.mapper.refund.RefundMapper;
import doan.cuoiky.nhom1.dtos.mapper.route.RouteMapper;
import doan.cuoiky.nhom1.dtos.mapper.seat.SeatLayoutMapper;
import doan.cuoiky.nhom1.dtos.mapper.trip.TripMapper;
import doan.cuoiky.nhom1.dtos.mapper.user.UserMapper;
import doan.cuoiky.nhom1.dtos.mapper.vehicle.VehicleMapper;
import doan.cuoiky.nhom1.dtos.reponse.refund.RefundDetailResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutProjection;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripSearchProjection;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentMethod;
import doan.cuoiky.nhom1.shared.enums.payment.PaymentStatus;
import doan.cuoiky.nhom1.shared.enums.payment.RefundStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mapstruct.factory.Mappers;

/** Phần logic tự viết trong các mapper; code MapStruct sinh ra được chạy kèm theo. */
class MapperTest {
  private static final Instant AT = Instant.parse("2026-01-15T01:30:00Z");

  @Nested
  class Trips {
    private final TripMapper mapper = Mappers.getMapper(TripMapper.class);

    @ParameterizedTest
    @CsvSource(
        value = {"06:30:00,6h 30m", "NULL,0h 0m", "'',0h 0m", "sai,sai"},
        nullValues = "NULL")
    void formatDuration(String raw, String expected) {
      assertThat(mapper.formatDuration(raw)).isEqualTo(expected);
    }

    @Test
    void durationNeedsBothTimes() {
      Trip trip = trip(5, AT);
      assertThat(mapper.calculateDuration(trip)).isEqualTo("6h 30m");
      trip.setArrivalTime(null);
      assertThat(mapper.calculateDuration(trip)).isEqualTo("0h 0m");
      trip.setDepartureTime(null);
      assertThat(mapper.calculateDuration(trip)).isEqualTo("0h 0m");
    }

    @Test
    void searchProjection() {
      TripSearchProjection row = mock(TripSearchProjection.class);
      when(row.getRoutesFromProvince()).thenReturn("Sai Gon");
      when(row.getTripsDuration()).thenReturn("06:30:00");
      when(row.getTripsBasePrice()).thenReturn(BigDecimal.TEN);
      var dto = mapper.toDtoList(List.of(row)).get(0);
      assertThat(dto.getFrom()).isEqualTo("Sai Gon");
      assertThat(dto.getDuration()).isEqualTo("6h 30m");
      assertThat(dto.getPrice()).isEqualByComparingTo("10");
    }
  }

  @Nested
  class Bookings {
    private final BookingMapper mapper = Mappers.getMapper(BookingMapper.class);

    @Test
    void seatsComeFromTicketsThenFromBooking() {
      Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);
      assertThat(mapper.formatSeats(booking)).isEmpty();
      booking.setSeatNumbersJson(List.of("A1", "A2"));
      assertThat(mapper.formatSeats(booking)).isEqualTo("A1, A2");
      booking.setTickets(
          List.of(
              Ticket.builder().id(2L).seatNumber("B2").build(),
              Ticket.builder().id(1L).seatNumber("B1").build()));
      assertThat(mapper.toMyBookingDto(booking).getSeats()).isEqualTo("B1, B2");
      assertThat(mapper.toMyBookingDto(booking).getTickets()).hasSize(2);
      booking.setTickets(null);
      assertThat(mapper.formatSeats(booking)).isEqualTo("A1, A2");
    }

    @Test
    void nullSafeHelpers() {
      assertThat(mapper.mapTickets(null)).isEmpty();
      assertThat(mapper.formatTime(null)).isNull();
      assertThat(mapper.formatDate(null)).isNull();
      assertThat(mapper.formatTime(AT)).matches("\\d{2}:30");
      assertThat(mapper.formatDate(AT)).matches("1[45]/01/2026");
    }
  }

  @Nested
  class OperatorBookings {
    private final OperatorBookingMapper mapper = Mappers.getMapper(OperatorBookingMapper.class);
    private final Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);

    @Test
    void seatNumbersAreJoined() {
      assertThat(mapper.toListResponseDTO(booking).getSeatNumbers()).isNull();
      booking.setSeatNumbersJson(List.of());
      assertThat(mapper.toListResponseDTO(booking).getSeatNumbers()).isNull();
      booking.setSeatNumbersJson(List.of("A1", "A2"));
      var dto = mapper.toListResponseDTO(booking);
      assertThat(dto.getSeatNumbers()).isEqualTo("A1, A2");
      assertThat(dto.getRouteName()).isEqualTo("Sai Gon - Da Lat");
      assertThat(dto.getTotalPrice()).isEqualTo(400000L);
    }

    @Test
    void detailWithoutPaymentOrRefund() {
      booking.setPayments(null);
      booking.setRefunds(null);
      var dto = mapper.toDetailResponseDTO(booking);
      assertThat(dto.getPayments()).isNull();
      assertThat(dto.getRefund()).isNull();
      assertThat(dto.getVehicleType()).isNull();
    }

    @Test
    void detailShowsPaymentsAndLatestRefund() {
      Payment paid = payment(booking, PaymentStatus.SUCCESS, PaymentMethod.VN_PAY);
      paid.setPaidAt(AT);
      Payment empty = payment(booking, PaymentStatus.FAILED, PaymentMethod.PAYPAL);
      empty.setAmount(null);
      booking.setPayments(List.of(paid, empty));
      Refund old = refund(paid, RefundStatus.REJECTED);
      old.setId(1L);
      old.setCreatedAt(AT);
      Refund latest = refund(paid, RefundStatus.COMPLETED);
      latest.setId(2L);
      latest.setCreatedAt(AT.plusSeconds(60));
      latest.setRequestedAt(AT);
      latest.setCompletedAt(AT);
      booking.setRefunds(List.of(latest, old));

      var dto = mapper.toDetailResponseDTO(booking);

      assertThat(dto.getPayments()).extracting("amount").containsExactly(400000L, null);
      assertThat(dto.getPayments()).extracting("paidAt").containsExactly(AT.toString(), null);
      assertThat(dto.getRefund().getId()).isEqualTo(2L);
      assertThat(dto.getRefund().getApprovedAmount()).isEqualTo(360000L);
      assertThat(dto.getRefund().getCompletedAt()).isEqualTo(AT.toString());
    }

    @Test
    void refundWithMissingValues() {
      booking.setRefunds(
          List.of(Refund.builder().id(3L).createdAt(AT).status(RefundStatus.PENDING).build()));
      var refund = mapper.toDetailResponseDTO(booking).getRefund();
      assertThat(refund.getStatus()).isEqualTo("PENDING");
      assertThat(refund.getApprovedAmount()).isNull();
      assertThat(refund.getRequestedAt()).isNull();
    }
  }

  @Nested
  class Refunds {
    private final RefundMapper mapper = Mappers.getMapper(RefundMapper.class);

    @ParameterizedTest
    @CsvSource({"24,10%", "6,30%", "2,50%", "1,No refund"})
    void feePolicy(long hours, String expected) {
      assertThat(mapper.determineFeePolicy(hours)).startsWith(expected);
    }

    @Test
    void additionalFieldsNeedDepartureTime() {
      Booking booking = booking(1, BookingStatus.CONFIRMED, TransactionStatus.PAID);
      Refund refund =
          refund(
              payment(booking, PaymentStatus.SUCCESS, PaymentMethod.VN_PAY), RefundStatus.PENDING);
      assertThat(mapper.toRefundDetailResponseDTO(refund).getHoursUntilDeparture()).isEqualTo(48);

      RefundDetailResponseDTO dto = new RefundDetailResponseDTO();
      booking.getTrip().setDepartureTime(null);
      mapper.calculateAdditionalFields(dto, refund);
      booking.setTrip(null);
      mapper.calculateAdditionalFields(dto, refund);
      refund.setBooking(null);
      mapper.calculateAdditionalFields(dto, refund);
      assertThat(dto.getFeePolicy()).isNull();
    }
  }

  @Nested
  class SeatLayouts {
    private final SeatLayoutMapper mapper = Mappers.getMapper(SeatLayoutMapper.class);

    @Test
    void groupsByFloorAndSortsBySeatNumber() {
      var layout =
          mapper.toSeatLayouts(List.of(seatOn(2, "B1"), seatOn(1, "A2"), seatOn(1, "A1")), 5L, 2);
      assertThat(layout.getFloors()).extracting("floorNumber").containsExactly(1, 2);
      assertThat(layout.getFloors().get(0).getSeats())
          .extracting("seatNumber")
          .containsExactly("A1", "A2");
      assertThat(mapper.toSeatLayouts(null, 5L, 2).getFloors()).isEmpty();
    }

    private static SeatLayoutProjection seatOn(int floor, String number) {
      SeatLayoutProjection seat = mock(SeatLayoutProjection.class);
      when(seat.getFloorNumber()).thenReturn(floor);
      when(seat.getSeatNumber()).thenReturn(number);
      return seat;
    }
  }

  @Nested
  class Operators {
    private final OperatorMapper mapper = Mappers.getMapper(OperatorMapper.class);

    @Test
    void listAndAddress() {
      assertThat(mapper.toDtos(null)).isEmpty();
      assertThat(mapper.toDtos(List.of(operator(1)))).hasSize(1);
      assertThat(mapper.map("Q1").getAddress()).isEqualTo("Q1");
      assertThat(mapper.map(Address.builder().address("Q1").build())).isEqualTo("Q1");
      assertThat(mapper.map((Address) null)).isNull();
    }

    @Test
    void createWithLogo() {
      OperatorCreateRequestDTO request = new OperatorCreateRequestDTO();
      request.setName("Nha xe");
      Operator operator = mapper.toOperator(request, "logo.png");
      assertThat(operator.getName()).isEqualTo("Nha xe");
      assertThat(operator.getLogoUrl()).isEqualTo("logo.png");
      assertThat(mapper.toDto(operator).getOperator().getLogoUrl()).endsWith("/logo.png");
    }

    @Test
    void absoluteLogoUrlIsKept() {
      Operator operator = operator(1);
      operator.setLogoUrl("https://res.cloudinary.com/logo.png");
      assertThat(mapper.toDto(operator).getOperator().getLogoUrl())
          .isEqualTo("https://res.cloudinary.com/logo.png");
    }

    @Test
    void settings() {
      OperatorSettingMapper settings = Mappers.getMapper(OperatorSettingMapper.class);
      assertThat(settings.mapOperatorId(20).getId()).isEqualTo(20L);
      assertThat(settings.mapOperatorId(null)).isNull();
      assertThat(settings.map("Q1").getAddress()).isEqualTo("Q1");
      assertThat(settings.map((String) null)).isNull();
      assertThat(settings.map(Address.builder().address("Q1").build())).isEqualTo("Q1");
      assertThat(settings.map((Address) null)).isNull();
    }
  }

  @Test
  void listsOfRoutesAndPoints() {
    assertThat(Mappers.getMapper(RouteMapper.class).toDtos(null)).isEmpty();
    assertThat(Mappers.getMapper(PickupPointMapper.class).toDtos(null)).isEmpty();
    assertThat(Mappers.getMapper(DropOffPointMapper.class).toDtos(null)).isEmpty();
  }

  @Test
  void addressHelpersOfTripAndVehicle() {
    TripMapper trips = Mappers.getMapper(TripMapper.class);
    VehicleMapper vehicles = Mappers.getMapper(VehicleMapper.class);
    Address address = Address.builder().address("Q1").build();
    assertThat(List.of(trips.map(address), vehicles.map(address))).containsOnly("Q1");
    assertThat(trips.map("Q1").getAddress()).isEqualTo("Q1");
    assertThat(vehicles.map("Q1").getAddress()).isEqualTo("Q1");
    assertThat(trips.map((String) null)).isNull();
    assertThat(trips.map((Address) null)).isNull();
    assertThat(vehicles.map((String) null)).isNull();
    assertThat(vehicles.map((Address) null)).isNull();
  }

  @Test
  void avatarUrlOfUser() {
    UserMapper mapper = Mappers.getMapper(UserMapper.class);
    User user = user(1, "a@test.vn", "ADMIN");
    user.setAvatarUrl("https://res.cloudinary.com/a.png");
    assertThat(mapper.toUserRolesResponse(user).getUser().getAvatarUrl())
        .isEqualTo("https://res.cloudinary.com/a.png");
    user.setAvatarUrl("a.png");
    assertThat(mapper.toUserRolesResponse(user).getUser().getAvatarUrl()).endsWith("/a.png");
  }

  @Test
  void roleNameOfUser() {
    UserMapper mapper = Mappers.getMapper(UserMapper.class);
    User user = user(1, "a@test.vn", "ADMIN");
    assertThat(mapper.extractRoleName(user)).isEqualTo("ADMIN");
    user.setRoles(Set.of());
    assertThat(mapper.extractRoleName(user)).isNull();
    user.setRoles(null);
    assertThat(mapper.extractRoleName(user)).isNull();
  }
}
