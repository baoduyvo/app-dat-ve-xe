package doan.cuoiky.nhom1.dtos.mapper.points;

import doan.cuoiky.nhom1.dao.entities.group3.PickupPoint;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.points.PickupPointReponseDTO;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.points.PickupPointUpdateRequestDTO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapperConfig.class)
public interface PickupPointMapper extends EntityMapper<PickupPointReponseDTO, PickupPoint> {

  @Mapping(target = "pickup.uuid", source = "uuid")
  @Mapping(target = "pickup.id", source = "id")
  @Mapping(target = "pickup.locationName", source = "locationName")
  @Mapping(target = "pickup.address", source = "address")
  @Mapping(target = "pickup.latitude", source = "latitude")
  @Mapping(target = "pickup.longitude", source = "longitude")
  @Mapping(target = "pickup.displayOrder", source = "displayOrder")
  @Mapping(target = "pickup.isActive", source = "isActive")
  @Override
  PickupPointReponseDTO toDto(PickupPoint entity);

  @Override
  PickupPoint toEntity(PickupPointReponseDTO dto);

  @Mapping(target = "locationName", source = "locationName")
  @Mapping(target = "address", source = "address")
  @Mapping(target = "latitude", source = "latitude")
  @Mapping(target = "longitude", source = "longitude")
  @Mapping(target = "displayOrder", source = "displayOrder")
  @Mapping(target = "isActive", source = "isActive")
  PickupPoint toEntity(PickupPointCreateRequestDTO request);

  @Mapping(target = "locationName", source = "locationName")
  @Mapping(target = "address", source = "address")
  @Mapping(target = "latitude", source = "latitude")
  @Mapping(target = "longitude", source = "longitude")
  @Mapping(target = "displayOrder", source = "displayOrder")
  @Mapping(target = "isActive", source = "isActive")
  void toEntity(@MappingTarget PickupPoint entity, PickupPointUpdateRequestDTO request);

  default List<PickupPointReponseDTO> toDtos(List<PickupPoint> entities) {
    if (entities == null) return List.of();
    return entities.stream().map(this::toDto).toList();
  }
}
