package doan.cuoiky.nhom1.dtos.mapper.operation;

import doan.cuoiky.nhom1.dao.entities.group2.Operator;
import doan.cuoiky.nhom1.dao.entities.shared.Address;
import doan.cuoiky.nhom1.dtos.mapper.EntityMapper;
import doan.cuoiky.nhom1.dtos.mapper.MapperConfig;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorResponseDTO;
import doan.cuoiky.nhom1.dtos.reponse.operator.OperatorRevenueProjection;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorCreateRequestDTO;
import doan.cuoiky.nhom1.dtos.request.operator.OperatorUpdateRequestDTO;
import java.util.List;
import org.mapstruct.*;

@Mapper(config = MapperConfig.class)
public interface OperatorMapper extends EntityMapper<OperatorResponseDTO, Operator> {

  @Mapping(target = "operator.address", source = "address.address")
  @Mapping(target = "operator.city", source = "address.city")
  @Mapping(target = "operator.state", source = "address.state")
  @Mapping(target = "operator.country", source = "address.country")
  @Mapping(target = "operator.postalCode", source = "address.postalCode")
  @Mapping(target = "operator.uuid", source = "uuid")
  @Mapping(target = "operator.id", source = "id")
  @Mapping(target = "operator.name", source = "name")
  @Mapping(target = "operator.slug", source = "slug")
  @Mapping(target = "operator.email", source = "email")
  @Mapping(target = "operator.phone", source = "phone")
  @Mapping(target = "operator.logoUrl", source = "logoUrl")
  @Mapping(target = "operator.description", source = "description")
  @Mapping(target = "operator.isActive", source = "isActive")
  OperatorResponseDTO toDto(Operator entity);

  @Mapping(target = "address", source = "address.address")
  @Mapping(target = "city", source = "address.city")
  @Mapping(target = "state", source = "address.state")
  @Mapping(target = "country", source = "address.country")
  @Mapping(target = "postalCode", source = "address.postalCode")
  @Mapping(
      target = "logoUrl",
      expression =
          "java(entity.getLogoUrl() == null ? null : \"http://localhost:9000/vexeviet/\" + entity.getLogoUrl())")
  OperatorResponseDTO.OperatorResponse toOperatorResponse(Operator entity);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "address.address", source = "address")
  @Mapping(target = "address.city", source = "city")
  @Mapping(target = "address.state", source = "state")
  @Mapping(target = "address.country", source = "country")
  @Mapping(target = "address.postalCode", source = "postalCode")
  Operator toOperator(OperatorUpdateRequestDTO dto, @MappingTarget Operator entity);

  @Override
  Operator toEntity(OperatorResponseDTO entity);

  @Mapping(target = "email", source = "email")
  @Mapping(target = "name", source = "name")
  @Mapping(target = "slug", source = "slug")
  @Mapping(target = "businessLicense", source = "businessLicense")
  @Mapping(target = "taxCode", source = "taxCode")
  @Mapping(target = "phone", source = "phone")
  @Mapping(target = "description", source = "description")
  @Mapping(target = "address.address", source = "address")
  @Mapping(target = "address.city", source = "city")
  @Mapping(target = "address.state", source = "state")
  @Mapping(target = "address.country", source = "country")
  @Mapping(target = "address.postalCode", source = "postalCode")
  Operator toOperator(OperatorCreateRequestDTO request);

  OperatorResponseDTO.OperatorRevenueResponseDTO toDto(OperatorRevenueProjection projection);

  @Mapping(target = "email", source = "email")
  @Mapping(target = "name", source = "name")
  @Mapping(target = "slug", source = "slug")
  @Mapping(target = "businessLicense", source = "businessLicense")
  @Mapping(target = "taxCode", source = "taxCode")
  @Mapping(target = "phone", source = "phone")
  @Mapping(target = "description", source = "description")
  @Mapping(target = "address.address", source = "address")
  @Mapping(target = "address.city", source = "city")
  @Mapping(target = "address.state", source = "state")
  @Mapping(target = "address.country", source = "country")
  @Mapping(target = "address.postalCode", source = "postalCode")
  void updateOperator(@MappingTarget Operator operator, OperatorCreateRequestDTO request);

  @Mapping(target = "logoUrl", source = "logoName")
  default Operator toOperator(OperatorCreateRequestDTO request, String logoName) {
    Operator operator = toOperator(request);
    operator.setUser(null);
    operator.setLogoUrl(logoName);
    return operator;
  }

  default Address map(String value) {
    return Address.builder().address(value).build();
  }

  default String map(Address address) {
    return address != null ? address.getAddress() : null;
  }

  default List<OperatorResponseDTO> toDtos(List<Operator> entities) {
    if (entities == null) return List.of();
    return entities.stream().map(this::toDto).toList();
  }

  @AfterMapping
  default void afterMapping(@MappingTarget OperatorResponseDTO dto) {
    if (dto.getOperator().getLogoUrl() != null) {
      dto.getOperator()
          .setLogoUrl("http://localhost:9000/vexeviet/" + dto.getOperator().getLogoUrl());
    }
  }
}
