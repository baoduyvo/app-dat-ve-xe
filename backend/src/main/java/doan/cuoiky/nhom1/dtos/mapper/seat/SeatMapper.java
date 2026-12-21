package doan.cuoiky.nhom1.dtos.mapper.seat;

import doan.cuoiky.nhom1.dao.entities.group4.Seat;
import doan.cuoiky.nhom1.dao.entities.group4.SeatTemplate;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.seats.SeatReponseDTO;
import java.util.List;
import java.util.UUID;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class)
public interface SeatMapper extends EntityMapper<SeatReponseDTO, Seat> {

  @Mapping(target = "seat.uuid", source = "uuid")
  @Mapping(target = "seat.id", source = "id")
  @Mapping(target = "seat.seatNumber", source = "seatNumber")
  @Mapping(target = "seat.seatType", source = "seatType")
  @Mapping(target = "seat.floorNumber", source = "floorNumber")
  @Mapping(target = "seat.rowNumber", source = "rowNumber")
  @Mapping(target = "seat.priceMultiplier", source = "priceMultiplier")
  @Mapping(target = "seat.isAvailable", source = "isAvailable")
  @Override
  SeatReponseDTO toDto(Seat entity);

  @Override
  Seat toEntity(SeatReponseDTO dto);

  @Mapping(target = "id", ignore = true)
  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "vehicle", source = "vehicle")
  @Mapping(target = "seatNumber", source = "request.seatNumber")
  @Mapping(target = "seatType", source = "request.seatType")
  @Mapping(target = "floorNumber", source = "request.floorNumber")
  @Mapping(target = "rowNumber", source = "request.rowNumber")
  @Mapping(target = "columnNumber", source = "request.columnNumber")
  @Mapping(target = "priceMultiplier", source = "request.priceMultiplier")
  @Mapping(target = "isAvailable", source = "request.isAvailable")
  Seat toEntity(SeatTemplate request, Vehicle vehicle);

  @Override
  List<Seat> toEntities(List<SeatReponseDTO> seatReponseDTOS);

  @Override
  List<SeatReponseDTO> toDtos(List<Seat> seats);

  @AfterMapping
  default void generateUuid(@MappingTarget Seat seat) {
    seat.setUuid(UUID.randomUUID());
  }
}
