package doan.cuoiky.nhom1.dtos.mapper.promotion;

import doan.cuoiky.nhom1.dao.entities.group7.Promotion;
import doan.cuoiky.nhom1.dtos.reponse.promotion.PromotionResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface PromotionMapper {

  PromotionMapper INSTANCE = Mappers.getMapper(PromotionMapper.class);

  PromotionResponseDTO toPromotionResponseDTO(Promotion promotion);
}
