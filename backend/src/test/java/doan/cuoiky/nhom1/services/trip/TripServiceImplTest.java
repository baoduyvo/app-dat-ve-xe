package doan.cuoiky.nhom1.services.trip;

import static doan.cuoiky.nhom1.support.TestFixtures.booking;
import static doan.cuoiky.nhom1.support.TestFixtures.inHours;
import static doan.cuoiky.nhom1.support.TestFixtures.operator;
import static doan.cuoiky.nhom1.support.TestFixtures.route;
import static doan.cuoiky.nhom1.support.TestFixtures.trip;
import static doan.cuoiky.nhom1.support.TestFixtures.user;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.entities.group4.Seat;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.group6.Booking;
import doan.cuoiky.nhom1.dao.repositories.RouteRepository;
import doan.cuoiky.nhom1.dao.repositories.SeatInstanceRepository;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorMapper;
import doan.cuoiky.nhom1.dtos.mapper.points.PointsMapper;
import doan.cuoiky.nhom1.dtos.mapper.seat.SeatLayoutMapper;
import doan.cuoiky.nhom1.dtos.mapper.trip.TripMapper;
import doan.cuoiky.nhom1.dtos.reponse.points.PointProjection;
import doan.cuoiky.nhom1.dtos.reponse.points.PointResponseDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripBulkCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripSearchRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripUpdateRequestDTO;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.shared.enums.payment.TransactionStatus;
import doan.cuoiky.nhom1.shared.enums.trip.TripStatus;
import doan.cuoiky.nhom1.support.MockitoTestBase;
import doan.cuoiky.nhom1.validator.RouteValidation;
import doan.cuoiky.nhom1.validator.TripValidation;
import doan.cuoiky.nhom1.validator.VehicleValidation;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

class TripServiceImplTest extends MockitoTestBase {
  @Mock UserRepository userRepository;
  @Mock TripRepository tripRepository;
  @Mock RouteRepository routeRepository;
  @Mock SeatInstanceRepository seatInstanceRepository;
  @Mock TripValidation tripValidation;
  @Mock VehicleValidation vehicleValidation;
  @Mock RouteValidation routeValidation;
  @Spy TripMapper tripMapper = Mappers.getMapper(TripMapper.class);
  @Spy OperatorMapper operatorMapper = Mappers.getMapper(OperatorMapper.class);
  @Spy SeatLayoutMapper seatLayoutMapper = Mappers.getMapper(SeatLayoutMapper.class);
  @Spy PointsMapper pointsMapper = Mappers.getMapper(PointsMapper.class);
  @InjectMocks TripServiceImpl service;

  private final Operator operator = operator(20);

  @BeforeEach
  void login() {
    User user = user(1, "op@test.vn", "OPERATOR");
    user.setOperator(operator);
    loginAs(service, userRepository, user);
  }

  @Test
  void getTripOrThrow() {
    Trip trip = trip(5, inHours(1));
    when(tripRepository.findById(5L)).thenReturn(Optional.of(trip));
    assertThat(service.getTripOrThrow(5L)).isSameAs(trip);
    assertThatThrownBy(() -> service.getTripOrThrow(6L)).hasMessage("Trip not found");
  }

  @Test
  void createGeneratesSeatsWithPriceByMultiplier() {
    Vehicle vehicle =
        Vehicle.builder()
            .seats(
                List.of(
                    Seat.builder().seatNumber("A1").priceMultiplier(new BigDecimal("1.5")).build(),
                    Seat.builder().seatNumber("A2").build()))
            .build();
    Route route = route(10);
    when(vehicleValidation.validateVehicleForOperator(3L, 20L)).thenReturn(vehicle);
    when(routeValidation.validateRoute(10)).thenReturn(route);

    var response = service.create(createRequest());

    ArgumentCaptor<Trip> saved = ArgumentCaptor.forClass(Trip.class);
    verify(tripRepository).save(saved.capture());
    Trip trip = saved.getValue();
    assertThat(trip.getOperator()).isSameAs(operator);
    assertThat(trip.getVehicle()).isSameAs(vehicle);
    assertThat(trip.getRoute()).isSameAs(route);
    assertThat(trip.getStatus()).isEqualTo(TripStatus.SCHEDULED);
    assertThat(trip.getTotalSeats()).isEqualTo(2);
    assertThat(trip.getAvailableSeats()).isEqualTo(2);
    assertThat(trip.getSeatInstances())
        .extracting(SeatInstance::getSeatNumber)
        .containsExactly("A1", "A2");
    assertThat(trip.getSeatInstances().get(0).getPrice()).isEqualByComparingTo("300000");
    assertThat(trip.getSeatInstances().get(1).getPrice()).isEqualByComparingTo("200000");
    assertThat(trip.getSeatInstances())
        .allMatch(seat -> seat.getStatus() == SeatInstancesStatus.AVAILABLE);
    verify(seatInstanceRepository).saveAll(anyList());
    assertThat(response.getStatus()).isEqualTo(200);
    assertThat(response.getData().getTrip().getTripCode()).isEqualTo("SG-DL-01");
    assertThat(response.getData().getOperator().getId()).isEqualTo(20L);
  }

  @Test
  void bulkCreateAssignsCurrentOperator() {
    lenient()
        .when(vehicleValidation.validateVehicleForOperator(3L, 20L))
        .thenReturn(
            Vehicle.builder().seats(List.of(Seat.builder().seatNumber("A1").build())).build());
    lenient().when(routeValidation.validateRoute(10)).thenReturn(route(10));
    TripBulkCreateRequestDTO request = new TripBulkCreateRequestDTO();
    request.setTrips(List.of(createRequest(), createRequest()));

    var response = service.bulkCreate(request);

    assertThat(response.getData())
        .hasSize(2)
        .allMatch(dto -> dto.getOperator().getId().equals(20L));
    verify(tripRepository).saveAll(anyList());
  }

  @Test
  void bulkCreateAlsoSetsRouteVehicleAndSeats() {
    lenient()
        .when(vehicleValidation.validateVehicleForOperator(3L, 20L))
        .thenReturn(
            Vehicle.builder().seats(List.of(Seat.builder().seatNumber("A1").build())).build());
    lenient().when(routeValidation.validateRoute(10)).thenReturn(route(10));
    TripBulkCreateRequestDTO request = new TripBulkCreateRequestDTO();
    request.setTrips(List.of(createRequest()));

    service.bulkCreate(request);

    ArgumentCaptor<List<Trip>> saved = ArgumentCaptor.captor();
    verify(tripRepository).saveAll(saved.capture());
    Trip trip = saved.getValue().get(0);
    assertThat(trip.getRoute()).isNotNull();
    assertThat(trip.getVehicle()).isNotNull();
    assertThat(trip.getSeatInstances()).hasSize(1);
  }

  @Test
  void getById() {
    when(tripValidation.validateVehicle(5L, 20L)).thenReturn(trip(5, inHours(1)));
    assertThat(service.getById(5L).getData().getTrip().getId()).isEqualTo(5L);
  }

  @Test
  void updateChangesTrip() {
    Trip trip = trip(5, inHours(1));
    when(tripValidation.validateVehicle(5L, 20L)).thenReturn(trip);
    TripUpdateRequestDTO request = new TripUpdateRequestDTO();
    request.setTripCode("MOI");
    request.setBasePrice(new BigDecimal("150000"));
    request.setStatus("IN_PROGRESS");
    request.setPublished(false);

    service.update(5L, request);

    assertThat(trip.getTripCode()).isEqualTo("MOI");
    assertThat(trip.getBasePrice()).isEqualByComparingTo("150000");
    assertThat(trip.getStatus()).isEqualTo(TripStatus.IN_PROGRESS);
    assertThat(trip.getOperator()).isNotNull();
    verify(tripRepository).save(trip);
  }

  @Test
  void deleteIsSoftAndCancelsTrip() {
    Trip trip = trip(5, inHours(1));
    when(tripValidation.validateVehicle(5L, 20L)).thenReturn(trip);
    service.delete(5L);
    assertThat(trip.isDeleted()).isTrue();
    assertThat(trip.getPublished()).isFalse();
    assertThat(trip.getStatus()).isEqualTo(TripStatus.CANCELLED);
    verify(tripRepository).save(trip);
  }

  @Test
  void searchSortsByDepartureTime() {
    ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
    when(tripRepository.findAll(any(Specification.class), pageable.capture()))
        .thenReturn(new PageImpl<>(List.of(trip(5, inHours(1)))));

    var data = service.searchTrips(new TripSearchRequestDTO()).getData();

    assertThat(data).hasSize(1);
    assertThat(data.get(0).getFrom()).isEqualTo("Sai Gon");
    assertThat(data.get(0).getDuration()).isEqualTo("6h 30m");
    assertThat(pageable.getValue().getSort())
        .isEqualTo(Sort.by(Sort.Direction.ASC, "departureTime"));
  }

  @Test
  void seatLayoutOfTripWithoutSeats() {
    when(tripRepository.findSeatLayoutByTripId(5L, 1L)).thenReturn(List.of());
    when(tripRepository.findFloorCountByTripId(5L)).thenReturn(2);
    var layout = service.getSeatLayoutByTripId(5L).getData();
    assertThat(layout.getTripId()).isEqualTo(5L);
    assertThat(layout.getFloorCount()).isEqualTo(2);
    assertThat(layout.getFloors()).isEmpty();
  }

  @Test
  void pointsAreSortedByOrderWithNullsLast() {
    List<PointProjection> points = List.of(point(1L, null), point(2L, 2), point(3L, 1));
    when(tripRepository.findPickupPointsByTripId(5L)).thenReturn(points);
    when(tripRepository.findDropOffsByTripId(5L)).thenReturn(points);
    assertThat(service.getPickupPointsByTrip(5L).getData())
        .extracting(PointResponseDTO::getId)
        .containsExactly(3L, 2L, 1L);
    assertThat(service.getDropOffsByTrip(5L).getData())
        .extracting(PointResponseDTO::getId)
        .containsExactly(3L, 2L, 1L);
  }

  @Test
  void popularRoutesCountOnlyRecentConfirmedBookings() {
    Route quiet = routeWithTrips(1, "100000", "300000");
    Route busy = routeWithTrips(2, "150000");
    busy.getTrips().get(0).getBookings().add(bookedAt(BookingStatus.CONFIRMED, -1));
    busy.getTrips().get(0).getBookings().add(bookedAt(BookingStatus.COMPLETED, -1));
    busy.getTrips().get(0).getBookings().add(bookedAt(BookingStatus.CANCELLED, -1));
    busy.getTrips().get(0).getBookings().add(bookedAt(BookingStatus.CONFIRMED, -24 * 31));
    when(tripRepository.findPopularRouteIds(any(), eq(5))).thenReturn(List.of(1L, 2L));
    when(routeRepository.findByIdsWithRelations(List.of(1L, 2L))).thenReturn(List.of(quiet, busy));

    var data = service.getPopularRoutes(5).getData();

    assertThat(data).extracting("routeId").containsExactly(2L, 1L);
    assertThat(data).extracting("totalBookings").containsExactly(2, 0);
    assertThat(data.get(1).getMinPrice()).isEqualByComparingTo("100000");
    assertThat(data.get(1).getMaxPrice()).isEqualByComparingTo("300000");
    assertThat(data.get(1).getTotalTrips()).isEqualTo(2);
  }

  @Test
  void popularFallsBackToFeatured() {
    when(tripRepository.findPopularRouteIds(any(), eq(5))).thenReturn(List.of());
    when(tripRepository.findFeaturedRouteIds(any(), eq(5))).thenReturn(List.of(1L));
    Route route = routeWithTrips(1, "100000");
    route.getTrips().get(0).setOperator(null);
    when(routeRepository.findByIdsWithRelations(List.of(1L))).thenReturn(List.of(route));

    var data = service.getPopularRoutes(5).getData();

    assertThat(data).hasSize(1);
    assertThat(data.get(0).getOperatorName()).isNull();
    assertThat(data.get(0).getTotalBookings()).isZero();
  }

  @Test
  void featuredIsEmptyWhenNoRoute() {
    when(tripRepository.findFeaturedRouteIds(any(), eq(5))).thenReturn(List.of());
    assertThat(service.getFeaturedRoutes(5).getData()).isEmpty();
  }

  @Test
  void popularSkipsRoutesWithoutActiveTrip() {
    when(tripRepository.findPopularRouteIds(any(), eq(5))).thenReturn(List.of(1L, 2L));
    when(routeRepository.findByIdsWithRelations(List.of(1L, 2L)))
        .thenReturn(List.of(routeWithTrips(1), routeWithTrips(2, "100000")));
    assertThat(service.getPopularRoutes(5).getData()).extracting("routeId").containsExactly(2L);

    when(tripRepository.findFeaturedRouteIds(any(), eq(5))).thenReturn(List.of(1L, 2L));
    assertThat(service.getFeaturedRoutes(5).getData()).extracting("routeId").containsExactly(2L);
  }

  private static Route routeWithTrips(long id, String... prices) {
    Route route = route(id);
    for (String price : prices) {
      Trip trip = trip(id, inHours(5));
      trip.setBasePrice(new BigDecimal(price));
      route.getTrips().add(trip);
    }
    return route;
  }

  private static Booking bookedAt(BookingStatus status, long hours) {
    Booking booking = booking(1, status, TransactionStatus.PAID);
    booking.setCreatedAt(inHours(hours));
    return booking;
  }

  private static PointProjection point(Long id, Integer order) {
    PointProjection point = mock(PointProjection.class);
    lenient().when(point.getId()).thenReturn(id);
    lenient().when(point.getOrder()).thenReturn(order);
    return point;
  }

  private static TripCreateRequestDTO createRequest() {
    TripCreateRequestDTO request = new TripCreateRequestDTO();
    request.setTripCode("SG-DL-01");
    request.setDepartureTime(Date.from(inHours(24)));
    request.setArrivalTime(Date.from(inHours(30)));
    request.setBasePrice(new BigDecimal("200000"));
    request.setTotalSeats(99);
    request.setAvailableSeats(99);
    request.setStatus("SCHEDULED");
    request.setPublished(true);
    request.setVehicleId(3L);
    request.setRouteId(10);
    return request;
  }
}
