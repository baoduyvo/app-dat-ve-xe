package doan.cuoiky.nhom1.dtos.mapper.points;

import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.points.PointProjection;
import doan.cuoiky.nhom1.dtos.reponse.points.PointResponseDTO;
import java.util.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

@Mapper(config = MapperConfig.class)
public interface PointsMapper {
  @Mappings({
    @Mapping(source = "id", target = "id"),
    @Mapping(source = "locationName", target = "name"),
    @Mapping(source = "address", target = "address"),
    @Mapping(source = "order", target = "order")
  })
  PointResponseDTO toDto(PointProjection projection);

  List<PointResponseDTO> toDtoList(List<PointProjection> projections);
}
