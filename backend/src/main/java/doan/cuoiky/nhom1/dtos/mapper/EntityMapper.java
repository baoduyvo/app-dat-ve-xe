package doan.cuoiky.nhom1.dtos.mapper;

import java.util.List;
import org.mapstruct.*;

public interface EntityMapper<D, E> {

  D toDto(E e);

  E toEntity(D d);

  List<D> toDtos(List<E> es);

  List<E> toEntities(List<D> ds);

  @Named("partialUpdate")
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "version", ignore = true)
  void partialUpdate(@MappingTarget E e, D d);
}
