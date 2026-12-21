package doan.cuoiky.nhom1.dtos.mapper.vehicle;

import com.fasterxml.jackson.databind.ObjectMapper;
import doan.cuoiky.nhom1.dao.entities.group4.Vehicle;
import doan.cuoiky.nhom1.dao.entities.shared.Address;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.vehicle.VehicleReponseDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.vehicle.VehicleUpdateRequestDTO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapperConfig.class)
public interface VehicleMapper extends EntityMapper<VehicleReponseDTO, Vehicle> {

  ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  @Mapping(target = "vehicle.uuid", source = "uuid")
  @Mapping(target = "vehicle.id", source = "id")
  @Mapping(target = "vehicle.plateNumber", source = "plateNumber")
  @Mapping(target = "vehicle.vehicleType", source = "vehicleType")
  @Mapping(target = "vehicle.brand", source = "brand")
  @Mapping(target = "vehicle.model", source = "model")
  @Mapping(target = "vehicle.manufactureYear", source = "manufactureYear")
  @Mapping(target = "vehicle.totalSeats", source = "totalSeats")
  @Mapping(target = "vehicle.floorCount", source = "floorCount")
  @Mapping(target = "vehicle.amenities", source = "amenitiesJson")
  @Mapping(target = "vehicle.seatMapConfig", source = "seatMapConfigJson")
  @Mapping(target = "vehicle.active", source = "active")
  @Override
  VehicleReponseDTO toDto(Vehicle vehicle);

  @Override
  Vehicle toEntity(VehicleReponseDTO vehicleReponseDTO);

  @Mapping(target = "plateNumber", source = "plateNumber")
  @Mapping(target = "vehicleType", source = "vehicleType")
  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "model", source = "model")
  @Mapping(target = "manufactureYear", source = "manufactureYear")
  @Mapping(target = "amenitiesJson", source = "amenities")
  @Mapping(target = "seatMapConfigJson", source = "seatMapConfig")
  Vehicle toEntity(VehicleCreateRequestDTO request);

  @Mapping(target = "operator", ignore = true)
  @Mapping(target = "plateNumber", source = "plateNumber")
  @Mapping(target = "vehicleType", source = "vehicleType")
  @Mapping(target = "brand", source = "brand")
  @Mapping(target = "model", source = "model")
  @Mapping(target = "manufactureYear", source = "manufactureYear")
  @Mapping(target = "totalSeats", source = "totalSeats")
  @Mapping(target = "floorCount", source = "floorCount")
  @Mapping(target = "amenitiesJson", source = "amenities")
  @Mapping(target = "seatMapConfigJson", source = "seatMapConfig")
  void toEntity(@MappingTarget Vehicle entity, VehicleUpdateRequestDTO request);

  List<VehicleReponseDTO.VehicleReponse> toVehicles(List<Vehicle> entities);

  default Address map(String value) {
    if (value == null) return null;
    return Address.builder().address(value).build();
  }

  default String map(Address address) {
    return address != null ? address.getAddress() : null;
  }
}
