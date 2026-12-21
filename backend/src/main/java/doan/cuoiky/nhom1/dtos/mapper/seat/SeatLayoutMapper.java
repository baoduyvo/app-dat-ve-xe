package doan.cuoiky.nhom1.dtos.mapper.seat;

import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutProjection;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatLayoutResponseDTO;
import java.util.*;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(config = MapperConfig.class)
public interface SeatLayoutMapper {

  @Mappings({
    @Mapping(source = "seatInstanceId", target = "seatInstanceId"),
    @Mapping(source = "seatNumber", target = "seatNumber"),
    @Mapping(source = "seatType", target = "seatType"),
    @Mapping(source = "rowNumber", target = "rowNumber"),
    @Mapping(source = "columnNumber", target = "columnNumber"),
    @Mapping(source = "price", target = "price"),
    @Mapping(source = "status", target = "status"),
    @Mapping(source = "heldUntil", target = "heldUntil"),
    @Mapping(source = "isHeldByMe", target = "heldByMe")
  })
  SeatLayoutResponseDTO.SeatDTO toSeatLayout(SeatLayoutProjection projection);

  default SeatLayoutResponseDTO toSeatLayouts(
      List<SeatLayoutProjection> projections, Long tripId, Integer floorCount) {

    SeatLayoutResponseDTO response = new SeatLayoutResponseDTO();
    response.setTripId(tripId);
    response.setFloorCount(floorCount);

    if (projections == null || projections.isEmpty()) {
      response.setFloors(Collections.emptyList());
      return response;
    }

    Map<Integer, List<SeatLayoutProjection>> floorMap =
        projections.stream()
            .collect(
                Collectors.groupingBy(
                    SeatLayoutProjection::getFloorNumber, TreeMap::new, Collectors.toList()));

    List<SeatLayoutResponseDTO.FloorDTO> floors = new ArrayList<>();

    for (var entry : floorMap.entrySet()) {
      SeatLayoutResponseDTO.FloorDTO floor = new SeatLayoutResponseDTO.FloorDTO();
      floor.setFloorNumber(entry.getKey());

      List<SeatLayoutResponseDTO.SeatDTO> seats =
          entry.getValue().stream()
              .map(this::toSeatLayout)
              .sorted(Comparator.comparing(SeatLayoutResponseDTO.SeatDTO::getSeatNumber))
              .toList();

      floor.setSeats(seats);
      floors.add(floor);
    }

    response.setFloors(floors);
    return response;
  }
}
