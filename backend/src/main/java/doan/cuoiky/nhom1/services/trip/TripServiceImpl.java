package doan.cuoiky.nhom1.services.trip;

import doan.cuoiky.nhom1.dao.entities.group1.User;
import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dao.entities.group4.Seat;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.entities.group5.SeatInstance;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.repositories.RouteRepository;
import doan.cuoiky.nhom1.dao.repositories.SeatInstanceRepository;
import doan.cuoiky.nhom1.dao.repositories.TripRepository;
import doan.cuoiky.nhom1.dao.repositories.UserRepository;
import doan.cuoiky.nhom1.dtos.mapper.operation.OperatorMapper;
import doan.cuoiky.nhom1.dtos.mapper.points.PointsMapper;
import doan.cuoiky.nhom1.dtos.mapper.seat.SeatLayoutMapper;
import doan.cuoiky.nhom1.dtos.mapper.trip.TripMapper;
import doan.cuoiky.nhom1.dtos.reponse.BaseResponse;
import doan.cuoiky.nhom1.dtos.reponse.points.PointResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.route.PopularTripResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutProjection;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripResponseDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripBulkCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripSearchRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripUpdateRequestDTO;
import doan.cuoiky.nhom1.facade.BaseFacade;
import doan.cuoiky.nhom1.shared.constant.MessageConst;
import doan.cuoiky.nhom1.shared.enums.booking.BookingStatus;
import doan.cuoiky.nhom1.shared.enums.booking.SeatInstancesStatus;
import doan.cuoiky.nhom1.shared.enums.trip.TripStatus;
import doan.cuoiky.nhom1.validator.RouteValidation;
import doan.cuoiky.nhom1.validator.TripValidation;
import doan.cuoiky.nhom1.validator.VehicleValidation;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j(topic = "TRIP-SERVICE")
@RequiredArgsConstructor
public class TripServiceImpl extends BaseFacade implements TripService {

  @Getter(AccessLevel.PROTECTED)
  private final UserRepository userRepository;

  private final TripRepository tripRepo;
  private final RouteRepository routeRepo;
  private final SeatInstanceRepository seatInstanceRepo;

  private final TripMapper tripMapper;
  private final OperatorMapper operatorMapper;
  private final SeatLayoutMapper seatLayoutMapper;
  private final PointsMapper pointsMapper;

  private final TripValidation tripValidation;
  private final VehicleValidation vehicleValidation;
  private final RouteValidation routeValidation;

  @Override
  public Trip getTripOrThrow(Long tripId) {

    return tripRepo.findById(tripId).orElseThrow(() -> new RuntimeException("Trip not found"));
  }

  @Override
  @Transactional
  public BaseResponse<TripResponseDTO> create(TripCreateRequestDTO request) {
    Operator operator = getCurrentUser().getOperator();

    Trip trip = buildTrip(request, operator);
    tripRepo.save(trip);

    // Tạo SeatInstances từ Vehicle.Seats
    createSeatInstancesForTrip(trip);

    TripResponseDTO tripResponseDTO = tripMapper.toDto(trip);
    tripResponseDTO.setOperator(operatorMapper.toOperatorResponse(operator));

    return BaseResponse.<TripResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.CREATE_SUCCESS)
        .data(tripResponseDTO)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<List<TripResponseDTO>> bulkCreate(TripBulkCreateRequestDTO request) {
    log.info("Bulk create trips...");

    Operator operator = getCurrentUser().getOperator();

    List<Trip> trips = request.getTrips().stream().map(dto -> buildTrip(dto, operator)).toList();

    tripRepo.saveAll(trips);
    trips.forEach(this::createSeatInstancesForTrip);

    List<TripResponseDTO> responses =
        trips.stream()
            .map(
                trip -> {
                  TripResponseDTO res = tripMapper.toDto(trip);
                  res.setOperator(operatorMapper.toOperatorResponse(operator));
                  return res;
                })
            .toList();

    return BaseResponse.<List<TripResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.CREATE_SUCCESS)
        .data(responses)
        .build();
  }

  @Override
  public BaseResponse<TripResponseDTO> getById(Long id) {
    log.info("trip Service get by id and op id ...!");
    Operator operator = getCurrentUser().getOperator();
    Trip trip = tripValidation.validateVehicle(id, operator.getId());
    TripResponseDTO tripResponseDTO = tripMapper.toDto(trip);
    tripResponseDTO.setOperator(operatorMapper.toOperatorResponse(trip.getOperator()));
    return BaseResponse.<TripResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(tripResponseDTO)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<TripResponseDTO> update(Long id, TripUpdateRequestDTO request) {
    log.info("trip Service update by id and op id ...!");
    Operator operator = getCurrentUser().getOperator();
    Trip trip = tripValidation.validateVehicle(id, operator.getId());

    tripMapper.toEntity(trip, request);
    tripRepo.save(trip);

    TripResponseDTO tripResponseDTO = tripMapper.toDto(trip);
    tripResponseDTO.setOperator(operatorMapper.toOperatorResponse(trip.getOperator()));

    return BaseResponse.<TripResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(tripResponseDTO)
        .build();
  }

  @Override
  public BaseResponse<Void> delete(Long id) {
    log.info("trip Service delete by id and op id ...!");
    Operator operator = getCurrentUser().getOperator();
    Trip trip = tripValidation.validateVehicle(id, operator.getId());
    trip.setStatus(TripStatus.CANCELLED);
    trip.setPublished(false);
    trip.markDeleted();
    tripRepo.save(trip);
    return BaseResponse.<Void>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.UPDATE_SUCCESS)
        .data(null)
        .build();
  }

  @Override
  public BaseResponse<List<TripResponseDTO.TripProjectionResponse>> searchTrips(
      TripSearchRequestDTO request) {

    Specification<Trip> spec = request.specification();

    Pageable pageable =
        PageRequest.of(0, Integer.MAX_VALUE, Sort.by(Sort.Direction.ASC, "departureTime"));

    Page<Trip> tripPage = tripRepo.findAll(spec, pageable);
    List<Trip> trips = tripPage.getContent();

    List<TripResponseDTO.TripProjectionResponse> response = tripMapper.toProjectionDtoList(trips);

    return BaseResponse.<List<TripResponseDTO.TripProjectionResponse>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(response)
        .build();
  }

  @Override
  @Transactional
  public BaseResponse<SeatLayoutResponseDTO> getSeatLayoutByTripId(Long tripId) {

    log.info("Get seat layout for tripId={}", tripId);

    User user = getCurrentUser();
    List<SeatLayoutProjection> projections = tripRepo.findSeatLayoutByTripId(tripId, user.getId());

    Integer floorCount = tripRepo.findFloorCountByTripId(tripId);
    SeatLayoutResponseDTO data = seatLayoutMapper.toSeatLayouts(projections, tripId, floorCount);

    log.info("Projection size = {}", projections.size());

    return BaseResponse.<SeatLayoutResponseDTO>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(data)
        .build();
  }

  @Override
  public BaseResponse<List<PointResponseDTO>> getPickupPointsByTrip(Long tripId) {
    log.info("Get PickupPoints for tripId={}", tripId);
    var projections = tripRepo.findPickupPointsByTripId(tripId);

    List<PointResponseDTO> data =
        pointsMapper.toDtoList(projections).stream()
            .sorted(
                Comparator.comparing(
                    PointResponseDTO::getOrder, Comparator.nullsLast(Integer::compareTo)))
            .toList();
    return BaseResponse.<List<PointResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(data)
        .build();
  }

  @Override
  public BaseResponse<List<PointResponseDTO>> getDropOffsByTrip(Long tripId) {
    log.info("Get DropOffs for tripId={}", tripId);
    var projections = tripRepo.findDropOffsByTripId(tripId);

    List<PointResponseDTO> data =
        pointsMapper.toDtoList(projections).stream()
            .sorted(
                Comparator.comparing(
                    PointResponseDTO::getOrder, Comparator.nullsLast(Integer::compareTo)))
            .toList();
    return BaseResponse.<List<PointResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(data)
        .build();
  }

  /** Dựng chuyến mới kèm xe và tuyến đã kiểm tra, dùng cho cả tạo một và tạo nhiều chuyến */
  private Trip buildTrip(TripCreateRequestDTO request, Operator operator) {
    Vehicle vehicle =
        vehicleValidation.validateVehicleForOperator(request.getVehicleId(), operator.getId());
    Route route = routeValidation.validateRoute(request.getRouteId());

    Trip trip = tripMapper.toEntity(request);
    trip.setOperator(operator);
    trip.setVehicle(vehicle);
    trip.setRoute(route);
    trip.setStatus(TripStatus.SCHEDULED);
    return trip;
  }

  private void createSeatInstancesForTrip(Trip trip) {

    if (!trip.getSeatInstances().isEmpty()) return;

    List<SeatInstance> instances = new ArrayList<>();

    for (Seat seat : trip.getVehicle().getSeats()) {
      SeatInstance seatInstance =
          SeatInstance.builder()
              .trip(trip)
              .seat(seat)
              .seatNumber(seat.getSeatNumber())
              .status(SeatInstancesStatus.AVAILABLE)
              .price(
                  trip.getBasePrice()
                      .multiply(
                          seat.getPriceMultiplier() != null
                              ? seat.getPriceMultiplier()
                              : BigDecimal.ONE))
              .build();

      instances.add(seatInstance);
    }

    seatInstanceRepo.saveAll(instances);
    trip.getSeatInstances().addAll(instances);

    trip.setTotalSeats(instances.size());
    trip.setAvailableSeats(instances.size());
  }

  /** Get popular routes based on booking statistics (last 30 days) */
  @Override
  @Transactional(readOnly = true)
  public BaseResponse<List<PopularTripResponseDTO>> getPopularRoutes(int limit) {

    Instant since = Instant.now().minus(30, ChronoUnit.DAYS);

    List<Long> routeIds = tripRepo.findPopularRouteIds(since, limit);

    if (routeIds.isEmpty()) {
      return getFeaturedRoutes(limit);
    }

    List<Route> routes = routeRepo.findByIdsWithRelations(routeIds);

    List<PopularTripResponseDTO> data =
        routes.stream()
            .map(route -> buildPopularTripDTO(route, since))
            .filter(Objects::nonNull)
            .sorted(Comparator.comparing(PopularTripResponseDTO::getTotalBookings).reversed())
            .limit(limit)
            .toList();

    return BaseResponse.<List<PopularTripResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(data)
        .build();
  }

  /** Get featured routes (manually curated by display order) */
  @Override
  @Transactional(readOnly = true)
  public BaseResponse<List<PopularTripResponseDTO>> getFeaturedRoutes(int limit) {

    Instant now = Instant.now();

    List<Long> routeIds = tripRepo.findFeaturedRouteIds(now, limit);

    if (routeIds.isEmpty()) {
      log.warn("No featured routes found");
      return BaseResponse.<List<PopularTripResponseDTO>>builder()
          .status(HttpStatus.OK.value())
          .message(MessageConst.GET_SUCCESS)
          .data(List.of())
          .build();
    }

    List<Route> routes = routeRepo.findByIdsWithRelations(routeIds);

    List<PopularTripResponseDTO> data =
        routes.stream()
            .map(route -> buildPopularTripDTO(route, null))
            .filter(Objects::nonNull)
            .limit(limit)
            .toList();

    return BaseResponse.<List<PopularTripResponseDTO>>builder()
        .status(HttpStatus.OK.value())
        .message(MessageConst.GET_SUCCESS)
        .data(data)
        .build();
  }

  /**
   * Build PopularTripResponseDTO from Route entity Aggregates prices, trips, bookings in service
   * layer
   */
  private PopularTripResponseDTO buildPopularTripDTO(Route route, Instant since) {

    List<Trip> activeTrips =
        route.getTrips().stream()
            .filter(
                t -> !t.isDeleted() && t.getStatus() == TripStatus.SCHEDULED && t.getPublished())
            .toList();

    if (activeTrips.isEmpty()) {
      return null;
    }

    BigDecimal minPrice =
        activeTrips.stream()
            .map(Trip::getBasePrice)
            .min(BigDecimal::compareTo)
            .orElse(BigDecimal.ZERO);

    BigDecimal maxPrice =
        activeTrips.stream()
            .map(Trip::getBasePrice)
            .max(BigDecimal::compareTo)
            .orElse(BigDecimal.ZERO);

    int totalBookings = 0;
    if (since != null) {
      totalBookings =
          (int)
              activeTrips.stream()
                  .flatMap(trip -> trip.getBookings().stream())
                  .filter(
                      booking ->
                          (booking.getStatus() == BookingStatus.CONFIRMED
                                  || booking.getStatus() == BookingStatus.COMPLETED)
                              && booking.getCreatedAt().isAfter(since))
                  .count();
    }

    Operator operator = activeTrips.get(0).getOperator();

    return PopularTripResponseDTO.builder()
        .routeId(route.getId())
        .fromProvince(route.getFromProvince())
        .toProvince(route.getToProvince())
        .routeName(route.getName())
        .minPrice(minPrice)
        .maxPrice(maxPrice)
        .totalTrips(activeTrips.size())
        .totalBookings(totalBookings)
        .operatorLogoUrl(operator != null ? operator.getLogoUrl() : null)
        .operatorName(operator != null ? operator.getName() : null)
        .build();
  }
}
