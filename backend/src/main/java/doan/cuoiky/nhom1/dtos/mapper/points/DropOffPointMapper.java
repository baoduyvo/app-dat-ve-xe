package doan.cuoiky.nhom1.dtos.mapper.points;

import doan.cuoiky.nhom1.dao.entities.group3.DropoffPoint;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.points.DropoffPointReponseDTO;
import doan.cuoiky.nhom1.dtos.request.points.DropoffCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.points.DropoffUpdateRequestDTO;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(config = MapperConfig.class)
public interface DropOffPointMapper extends EntityMapper<DropoffPointReponseDTO, DropoffPoint> {

  @Mapping(target = "dropoff.uuid", source = "uuid")
  @Mapping(target = "dropoff.id", source = "id")
  @Mapping(target = "dropoff.locationName", source = "locationName")
  @Mapping(target = "dropoff.address", source = "address")
  @Mapping(target = "dropoff.latitude", source = "latitude")
  @Mapping(target = "dropoff.longitude", source = "longitude")
  @Mapping(target = "dropoff.displayOrder", source = "displayOrder")
  @Mapping(target = "dropoff.isActive", source = "isActive")
  @Override
  DropoffPointReponseDTO toDto(DropoffPoint entity);

  @Override
  DropoffPoint toEntity(DropoffPointReponseDTO dto);

  @Mapping(target = "locationName", source = "locationName")
  @Mapping(target = "address", source = "address")
  @Mapping(target = "latitude", source = "latitude")
  @Mapping(target = "longitude", source = "longitude")
  @Mapping(target = "displayOrder", source = "displayOrder")
  @Mapping(target = "isActive", source = "isActive")
  DropoffPoint toEntity(DropoffCreateRequestDTO request);

  @Mapping(target = "locationName", source = "locationName")
  @Mapping(target = "address", source = "address")
  @Mapping(target = "latitude", source = "latitude")
  @Mapping(target = "longitude", source = "longitude")
  @Mapping(target = "displayOrder", source = "displayOrder")
  @Mapping(target = "isActive", source = "isActive")
  void toEntity(@MappingTarget DropoffPoint entity, DropoffUpdateRequestDTO request);

  default List<DropoffPointReponseDTO> toDtos(List<DropoffPoint> entities) {
    if (entities == null) return List.of();
    return entities.stream().map(this::toDto).toList();
  }
}
