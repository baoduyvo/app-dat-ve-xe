package doan.cuoiky.nhom1.dtos.mapper.route;

import doan.cuoiky.nhom1.dao.entities.group3.Route;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.booking_ticket.SearchLocationResponse;
import doan.cuoiky.nhom1.dtos.reponse.route.ProvinceProjection;
import doan.cuoiky.nhom1.dtos.reponse.route.RouteReponseDTO;
import doan.cuoiky.nhom1.dtos.request.route.RouteCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.route.RouteUpdateRequestDTO;
import java.util.List;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class)
public interface RouteMapper extends EntityMapper<RouteReponseDTO, Route> {

  @Mapping(target = "route.uuid", source = "uuid")
  @Mapping(target = "route.id", source = "id")
  @Mapping(target = "route.name", source = "name")
  @Mapping(target = "route.fromProvince", source = "fromProvince")
  @Mapping(target = "route.fromCity", source = "fromCity")
  @Mapping(target = "route.toProvince", source = "toProvince")
  @Mapping(target = "route.toCity", source = "toCity")
  @Mapping(target = "route.distanceKm", source = "distanceKm")
  @Mapping(target = "route.estimatedDurationMinutes", source = "estimatedDurationMinutes")
  @Mapping(target = "route.isPopular", source = "isPopular")
  @Mapping(target = "route.isActive", source = "isActive")
  @Override
  RouteReponseDTO toDto(Route entity);

  @Override
  Route toEntity(RouteReponseDTO routeReponseDTO);

  @Mapping(target = "name", source = "name")
  @Mapping(target = "fromProvince", source = "fromProvince")
  @Mapping(target = "fromCity", source = "fromCity")
  @Mapping(target = "toProvince", source = "toProvince")
  @Mapping(target = "toCity", source = "toCity")
  @Mapping(target = "distanceKm", source = "distanceKm")
  @Mapping(target = "estimatedDurationMinutes", source = "estimatedDurationMinutes")
  @Mapping(target = "isPopular", source = "isPopular")
  @Mapping(target = "isActive", source = "isActive")
  Route toEntity(RouteCreateRequestDTO request);

  @Mapping(target = "name", source = "name")
  @Mapping(target = "fromProvince", source = "fromProvince")
  @Mapping(target = "fromCity", source = "fromCity")
  @Mapping(target = "toProvince", source = "toProvince")
  @Mapping(target = "toCity", source = "toCity")
  @Mapping(target = "distanceKm", source = "distanceKm")
  @Mapping(target = "estimatedDurationMinutes", source = "estimatedDurationMinutes")
  @Mapping(target = "isPopular", source = "isPopular")
  @Mapping(target = "isActive", source = "isActive")
  void toEntity(@MappingTarget Route entity, RouteUpdateRequestDTO request);

  @Mapping(target = "province", source = "province")
  RouteReponseDTO.NameProvinceResponse toDto(ProvinceProjection provinceProjection);

  List<RouteReponseDTO.NameProvinceResponse> toProvinceDtoList(
      List<ProvinceProjection> provinceRespons);

  default List<RouteReponseDTO> toDtos(List<Route> entities) {
    if (entities == null) return List.of();
    return entities.stream().map(this::toDto).toList();
  }

  @Mapping(target = "id", source = "id")
  @Mapping(target = "locationName", source = "fromProvince")
  SearchLocationResponse toFromProvinceSearchLocation(Route route);

  @Mapping(target = "id", source = "id")
  @Mapping(target = "locationName", source = "toProvince")
  SearchLocationResponse toToProvinceSearchLocation(Route route);
}
