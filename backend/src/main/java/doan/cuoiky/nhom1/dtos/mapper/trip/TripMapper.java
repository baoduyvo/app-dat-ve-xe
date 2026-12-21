package doan.cuoiky.nhom1.dtos.mapper.trip;

import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.dao.entities.group5.Trip;
import doan.cuoiky.nhom1.dao.entities.shared.Address;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.trip.TripSearchProjection;
import doan.cuoiky.nhom1.dtos.request.trip.TripCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.trip.TripUpdateRequestDTO;
import java.util.List;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class)
public interface TripMapper extends EntityMapper<TripResponseDTO, Trip> {
  ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  @Mapping(target = "trip.uuid", source = "uuid")
  @Mapping(target = "trip.id", source = "id")
  @Mapping(target = "trip.tripCode", source = "tripCode")
  @Mapping(target = "trip.departureTime", source = "departureTime")
  @Mapping(target = "trip.arrivalTime", source = "arrivalTime")
  @Mapping(target = "trip.basePrice", source = "basePrice")
  @Mapping(target = "trip.totalSeats", source = "totalSeats")
  @Mapping(target = "trip.availableSeats", source = "availableSeats")
  @Mapping(target = "trip.status", source = "status")
  @Mapping(target = "trip.published", source = "published")
  @Override
  TripResponseDTO toDto(Trip trip);

  @Override
  Trip toEntity(TripResponseDTO tripResponseDTO);

  @Mapping(target = "tripCode", source = "tripCode")
  @Mapping(target = "departureTime", source = "departureTime")
  @Mapping(target = "arrivalTime", source = "arrivalTime")
  @Mapping(target = "basePrice", source = "basePrice")
  @Mapping(target = "totalSeats", source = "totalSeats")
  @Mapping(target = "availableSeats", source = "availableSeats")
  @Mapping(target = "status", source = "status")
  @Mapping(target = "published", source = "published")
  Trip toEntity(TripCreateRequestDTO request);

  @Mapping(target = "operator", ignore = true)
  @Mapping(target = "tripCode", source = "tripCode")
  @Mapping(target = "departureTime", source = "departureTime")
  @Mapping(target = "arrivalTime", source = "arrivalTime")
  @Mapping(target = "basePrice", source = "basePrice")
  @Mapping(target = "totalSeats", source = "totalSeats")
  @Mapping(target = "availableSeats", source = "availableSeats")
  @Mapping(target = "status", source = "status")
  @Mapping(target = "published", source = "published")
  void toEntity(@MappingTarget Trip entity, TripUpdateRequestDTO request);

  @Mappings({
    // Route info
    @Mapping(source = "routesFromProvince", target = "from"),
    @Mapping(source = "routesToProvince", target = "to"),

    // Trip info
    @Mapping(source = "tripsId", target = "tripId"),
    @Mapping(source = "tripsUuid", target = "tripUuid"),
    @Mapping(source = "tripsDepartureDate", target = "departureDate"),
    @Mapping(source = "tripsDepartureTime", target = "departureTime"),
    @Mapping(source = "tripsArrivalTime", target = "arrivalTime"),
    @Mapping(source = "tripsDuration", target = "duration", qualifiedByName = "formatDuration"),
    @Mapping(source = "tripsBasePrice", target = "price"),
    @Mapping(source = "tripsAvailableSeats", target = "availableSeats"),

    // Operator info
    @Mapping(source = "operatorsId", target = "operatorsId"),
    @Mapping(source = "operatorsName", target = "operatorsName"),
    @Mapping(source = "operatorsLogoUrl", target = "operatorsLogoUrl"),
    @Mapping(source = "operatorsDescription", target = "operatorsDescription"),

    // Vehicle info
    @Mapping(source = "vehiclesType", target = "vehicleType"),
  })
  TripResponseDTO.TripProjectionResponse toDto(TripSearchProjection tripSearchProjection);

  @Named("formatDuration")
  default String formatDuration(String duration) {
    if (duration == null || duration.isEmpty()) {
      return "0h 0m";
    }

    try {
      String[] parts = duration.split(":");
      int hours = Integer.parseInt(parts[0]);
      int minutes = Integer.parseInt(parts[1]);

      return hours + "h " + minutes + "m";
    } catch (Exception e) {
      return duration;
    }
  }

  List<TripResponseDTO.TripProjectionResponse> toDtoList(
      List<TripSearchProjection> tripSearchProjections);

  List<TripResponseDTO.TripResponse> toVehicles(List<Trip> entities);

  default Address map(String value) {
    if (value == null) return null;
    return Address.builder().address(value).build();
  }

  default String map(Address address) {
    return address != null ? address.getAddress() : null;
  }

  // Map từ Trip entity sang TripProjectionResponse
  @Mappings({
    // Route info
    @Mapping(source = "route.fromProvince", target = "from"),
    @Mapping(source = "route.toProvince", target = "to"),

    // Trip info
    @Mapping(source = "id", target = "tripId"),
    @Mapping(source = "uuid", target = "tripUuid"),
    @Mapping(source = "departureTime", target = "departureDate"),
    @Mapping(source = "departureTime", target = "departureTime"),
    @Mapping(source = "arrivalTime", target = "arrivalTime"),
    @Mapping(target = "duration", expression = "java(calculateDuration(trip))"),
    @Mapping(source = "basePrice", target = "price"),
    @Mapping(source = "availableSeats", target = "availableSeats"),

    // Operator info
    @Mapping(source = "operator.id", target = "operatorsId"),
    @Mapping(source = "operator.name", target = "operatorsName"),
    @Mapping(source = "operator.logoUrl", target = "operatorsLogoUrl"),
    @Mapping(source = "operator.description", target = "operatorsDescription"),

    // Vehicle info
    @Mapping(source = "vehicle.vehicleType", target = "vehicleType"),
  })
  TripResponseDTO.TripProjectionResponse toProjectionDto(Trip trip);

  // Helper method to calculate duration
  default String calculateDuration(Trip trip) {
    if (trip.getDepartureTime() == null || trip.getArrivalTime() == null) {
      return "0h 0m";
    }

    try {
      long durationMinutes =
          java.time.Duration.between(trip.getDepartureTime(), trip.getArrivalTime()).toMinutes();

      long hours = durationMinutes / 60;
      long minutes = durationMinutes % 60;

      return hours + "h " + minutes + "m";
    } catch (Exception e) {
      return "0h 0m";
    }
  }

  // Map list of Trip entities
  List<TripResponseDTO.TripProjectionResponse> toProjectionDtoList(List<Trip> trips);
}
